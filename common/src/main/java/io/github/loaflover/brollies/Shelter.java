package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Who is sheltered, and what that costs their umbrella or rain outfit. */
public final class Shelter {
    /** How far above an entity's feet a canopy still counts. */
    private static final int PARASOL_REACH = 4;
    /** How far around a player their umbrella keeps blocks dry, and stops the drawn rain. */
    private static final double HELD_RADIUS = 1.3;
    /** Chance per tick (one in this many) of losing a point of durability in the rain. */
    private static final int RAIN_WEAR = 100;
    /** The sunburn check already passes only about once a second, so this gives a similar rate to rain. */
    private static final int SUN_WEAR = 4;
    private static final int GLIDE_WEAR = 20;
    /** Long enough to hide network jitter, short enough to end soon after the umbrella is put away. */
    private static final int GLIDE_TICKS = 12;
    private static final int GLIDE_RENEW = 4;
    /** Falls shorter than this (a normal jump is 1.25) do not open the glide. */
    private static final float GLIDE_START = 1.3F;

    /** How high smoke carries someone: from a campfire, and from one with a hay bale under it. */
    private static final int SMOKE = 10;
    private static final int SIGNAL_SMOKE = 24;
    /** Strength IV, about four blocks a second. */
    private static final int LIFT_STRENGTH = 3;

    private Shelter() {}

    /** A closed one keeps nothing off and does nothing else either, so all of this only looks at open ones. */
    public static boolean isOpen(LivingEntity entity, InteractionHand hand) {
        return UmbrellaItemBase.isOpen(entity.getItemInHand(hand));
    }

    public static boolean isHolding(LivingEntity entity, UmbrellaKind kind) {
        return handWith(entity, kind) != null;
    }

    private static InteractionHand handWith(LivingEntity entity, UmbrellaKind kind) {
        if (entity.getMainHandItem().getItem() instanceof UmbrellaItemBase u && u.kind == kind && isOpen(entity, InteractionHand.MAIN_HAND)) return InteractionHand.MAIN_HAND;
        if (entity.getOffhandItem().getItem() instanceof UmbrellaItemBase u && u.kind == kind && isOpen(entity, InteractionHand.OFF_HAND)) return InteractionHand.OFF_HAND;
        return null;
    }

    public static boolean holdsAny(LivingEntity entity) {
        return handWithAny(entity) != null;
    }

    private static InteractionHand handWithAny(LivingEntity entity) {
        if (isOpen(entity, InteractionHand.MAIN_HAND)) return InteractionHand.MAIN_HAND;
        if (isOpen(entity, InteractionHand.OFF_HAND)) return InteractionHand.OFF_HAND;
        return null;
    }

    public static boolean isSheltered(Entity entity) {
        return entity instanceof LivingEntity living && (handWithAny(living) != null || RainOutfit.keepsDry(living)) || isUnderParasol(entity) || PetCoat.isWorn(entity)
                || entity instanceof TamableAnimal pet && covers(pet.level(), pet.blockPosition()); // there is room for a pet under it too
    }

    public static boolean isUnderParasol(Entity entity) {
        return canopyHeight(entity.level(), entity.blockPosition()) != Integer.MIN_VALUE;
    }

    /** True when the umbrella this player holds is above the middle of this column. */
    public static boolean holdsUmbrellaOver(Player player, int x, int z) {
        double dx = x + 0.5 - player.getX();
        double dz = z + 0.5 - player.getZ();
        return dx * dx + dz * dz < HELD_RADIUS * HELD_RADIUS && !player.isSpectator() && handWithAny(player) != null;
    }

    /** Whether a canopy or a player's umbrella keeps this block dry. */
    public static boolean covers(Level level, BlockPos pos) {
        if (canopyHeight(level, pos) != Integer.MIN_VALUE) return true;
        for (Player player : level.players()) {
            double above = player.getY() - pos.getY();
            if (above > -2 && above < PARASOL_REACH && holdsUmbrellaOver(player, pos.getX(), pos.getZ())) return true;
        }
        return false;
    }

    /** Y of the block holding the canopy that covers this position, or MIN_VALUE when none does. */
    public static int canopyHeight(Level level, BlockPos feet) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = feet.getX() - 1; x <= feet.getX() + 1; x++) {
            for (int z = feet.getZ() - 1; z <= feet.getZ() + 1; z++) {
                // Most columns have nothing above the entity, and the height map says so cheaply.
                int top = Math.min(level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, feet.getY() + PARASOL_REACH);
                for (int y = feet.getY() + 1; y <= top; y++) {
                    if (covers(level.getBlockState(pos.set(x, y, z)), feet.getX() - x, feet.getZ() - z)) return y;
                }
            }
        }
        return Integer.MIN_VALUE;
    }

    public static boolean isCanopy(BlockState state) {
        return covers(state, 0, 0);
    }

    /** Whether this block shelters the column that far east and south of it. */
    public static boolean covers(BlockState state, int dx, int dz) {
        return state.getBlock() instanceof Canopy canopy && canopy.covers(state, dx, dz);
    }

    /** The game's own rule for "rain falls on this entity", before any umbrella is considered. */
    public static boolean rainReaches(Entity entity) {
        Level level = entity.level();
        if (!level.isRaining()) return false;
        BlockPos feet = entity.blockPosition();
        return level.isRainingAt(feet)
                || level.isRainingAt(BlockPos.containing(feet.getX(), entity.getBoundingBox().maxY, feet.getZ()));
    }

    /** Called when the sun would have set this mob on fire. Returns true when something shades it. */
    public static boolean blockSun(LivingEntity entity) {
        if (isUnderParasol(entity)) return true;
        InteractionHand hand = handWithAny(entity);
        if (hand == null) return false;
        wear(entity, hand, SUN_WEAR);
        return true;
    }

    /** Runs at the start of every living entity's tick, on the server only. */
    public static void tick(LivingEntity entity) {
        RainOutfit.splash(entity);
        InteractionHand hand = handWithAny(entity);
        if (hand == null) {
            if (Config.durability && RainOutfit.keepsDry(entity) && entity.getRandom().nextInt(RAIN_WEAR) == 0 && rainReaches(entity) && !isUnderParasol(entity)) {
                Compat.damageWorn(entity, RainOutfit.worn(entity));
            }
            return;
        }
        if (entity.getRandom().nextInt(RAIN_WEAR) == 0 && rainReaches(entity) && !isUnderParasol(entity)) {
            Patina.rainOn(entity, entity.getItemInHand(hand));
            wear(entity, hand, 1);
        }
        if (entity instanceof ServerPlayer player && player.tickCount % 20 == 0 && rainReaches(player) && !isUnderParasol(player)) Goals.dry(player, player.getItemInHand(hand));
        if (Config.slowFalling || Config.campfireLift) glide(entity);
    }

    private static void glide(LivingEntity entity) {
        if (entity.onGround() || entity.isPassenger() || entity.isInWater() || entity.isInLava()
                || entity.isFallFlying() || entity.onClimbable() || entity.isNoGravity()) return;
        if (entity instanceof Player player && player.getAbilities().flying) return;
        InteractionHand hand = handWith(entity, UmbrellaKind.PHANTOM);
        if (hand == null) return;

        if (Config.campfireLift && lift(entity, hand) || !Config.slowFalling) return;

        // The normal slow falling effect does the work, a few ticks at a time. That way the
        // server is in charge and the player's own game needs to be told nothing extra.
        MobEffectInstance current = entity.getEffect(MobEffects.SLOW_FALLING);
        if (current == null && entity.fallDistance < GLIDE_START) return;
        if (current != null && (current.getDuration() > GLIDE_TICKS || current.isInfiniteDuration())) return; // a real potion
        if (current == null || current.getDuration() <= GLIDE_RENEW) {
            entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, GLIDE_TICKS, 0, false, false, false));
        }
        entity.resetFallDistance();
        wear(entity, hand, GLIDE_WEAR);
    }

    /** Rises on campfire smoke. Also done with a normal effect, for the same reason. Sneaking lets go. */
    private static boolean lift(LivingEntity entity, InteractionHand hand) {
        if (entity.isShiftKeyDown()) return false;
        MobEffectInstance current = entity.getEffect(MobEffects.LEVITATION);
        if (current != null && (current.getDuration() > GLIDE_TICKS || current.isInfiniteDuration())) return false; // from something else
        if (current != null && current.getDuration() > GLIDE_RENEW) return true;
        if (!isInSmoke(entity.level(), entity.blockPosition())) return false;
        entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, GLIDE_TICKS, LIFT_STRENGTH, false, false, false));
        entity.resetFallDistance();
        wear(entity, hand, GLIDE_WEAR);
        if (entity instanceof Player player) Goals.rodeSmoke(player);
        return true;
    }

    /** Whether a lit campfire is burning below here or right beside that, with nothing solid in between. */
    public static boolean isInSmoke(Level level, BlockPos feet) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = feet.getX() - 1; x <= feet.getX() + 1; x++) {
            for (int z = feet.getZ() - 1; z <= feet.getZ() + 1; z++) {
                for (int down = 0; down <= SIGNAL_SMOKE; down++) {
                    BlockState state = level.getBlockState(pos.set(x, feet.getY() - down, z));
                    if (CampfireBlock.isLitCampfire(state)) {
                        if (down <= (state.getValue(CampfireBlock.SIGNAL_FIRE) ? SIGNAL_SMOKE : SMOKE)) return true;
                        break;
                    }
                    if (!state.getCollisionShape(level, pos).isEmpty()) break;
                }
            }
        }
        return false;
    }

    private static void wear(LivingEntity entity, InteractionHand hand, int oneIn) {
        if (Config.durability && entity.getRandom().nextInt(oneIn) == 0) {
            Compat.damageHeld(entity, hand);
        }
    }
}
