package io.github.loaflover.brollies;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/**
 * The hat, the coat and the boots of a Brellasmith. Hat and coat together keep rain off just like an umbrella in the hand does,
 * but not the sun. The boots splash.
 */
public final class RainOutfit {
    /** What it looks like when nobody has dyed it. */
    public static final int YELLOW = 0xF7C540;

    public enum Piece {
        HAT("rain_hat", EquipmentSlot.HEAD, 1, 11), COAT("raincoat", EquipmentSlot.CHEST, 3, 16), BOOTS("rubber_boots", EquipmentSlot.FEET, 1, 13);

        /** The game's own table of how long each kind of armour lasts, times what iron has. The protection is that of leather. */
        private static final int TOUGH = 15;

        public final String id;
        public final EquipmentSlot slot;
        public final int protection;
        public final int durability;

        Piece(String id, EquipmentSlot slot, int protection, int durability) {
            this.id = id;
            this.slot = slot;
            this.protection = protection;
            this.durability = durability * TOUGH;
        }

        public Item item() {
            return Content.OUTFIT.get(this);
        }

        public boolean isWornBy(LivingEntity entity) {
            return entity.getItemBySlot(slot).is(item());
        }
    }

    /** Ticks in the air before a landing counts. A step down does not. */
    private static final int LANDING = 5;
    private static final int PAUSE = 4;
    private static final double REACH = 1.6;

    /** Where the feet of somebody in boots were last. Only the server asks. */
    private static final class Steps {
        private double y;
        private int inAir;
        private int pause;
    }

    private static final Map<LivingEntity, Steps> STEPS = new WeakHashMap<>();

    private RainOutfit() {}

    public static boolean keepsDry(LivingEntity entity) {
        return Piece.COAT.isWornBy(entity) && Piece.HAT.isWornBy(entity);
    }

    /** Which of the two the next drop hits. They share the wear of one umbrella. */
    static EquipmentSlot worn(LivingEntity entity) {
        return (entity.getRandom().nextInt(3) == 0 ? Piece.HAT : Piece.COAT).slot;
    }

    /** Every tick, on the server, for everybody. */
    static void splash(LivingEntity entity) {
        if (!Piece.BOOTS.isWornBy(entity)) return;
        Steps steps = STEPS.computeIfAbsent(entity, e -> new Steps());
        boolean ground = entity.onGround();
        if (steps.pause > 0) steps.pause--;
        if (ground && steps.inAir >= LANDING) splash(entity, steps, true);
        else if (!ground && steps.inAir == 0 && entity.getY() > steps.y + 0.1) splash(entity, steps, false);
        steps.inAir = ground ? 0 : steps.inAir + 1;
        steps.y = entity.getY();
    }

    private static void splash(LivingEntity entity, Steps steps, boolean landed) {
        if (steps.pause > 0 || !(entity.level() instanceof ServerLevel level) || !level.isRaining() || entity.isInWater() || entity.isSpectator()) return;
        // Half a block up, so that slabs, paths and fields count too.
        double ground = landed ? entity.getY() : steps.y;
        BlockPos wet = BlockPos.containing(entity.getX(), ground + 0.5, entity.getZ());
        if (!level.isRainingAt(wet) || Shelter.isUnderParasol(entity)) return;
        steps.pause = PAUSE;
        level.sendParticles(ParticleTypes.SPLASH, entity.getX(), ground + 0.1, entity.getZ(), landed ? 30 : 14, 0.45, 0.05, 0.45, 0.1);
        level.sendParticles(ParticleTypes.RAIN, entity.getX(), ground + 0.1, entity.getZ(), landed ? 12 : 5, 0.6, 0.02, 0.6, 0);
        level.playSound(null, entity.getX(), ground, entity.getZ(), Content.splashSound, entity.getSoundSource(),
                landed ? 0.7F : 0.4F, (landed ? 0.9F : 1.15F) + 0.2F * entity.getRandom().nextFloat());
        for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(REACH, 0.5, REACH), e -> e != entity && e.isAlive())) {
            double top = near.getY() + near.getBbHeight() * 0.5;
            level.sendParticles(ParticleTypes.SPLASH, near.getX(), top, near.getZ(), 12, near.getBbWidth() * 0.4, near.getBbHeight() * 0.25, near.getBbWidth() * 0.4, 0.1);
            level.sendParticles(ParticleTypes.FALLING_WATER, near.getX(), top, near.getZ(), 5, near.getBbWidth() * 0.4, near.getBbHeight() * 0.25, near.getBbWidth() * 0.4, 0);
            if (!near.isOnFire()) continue;
            near.clearFire();
            level.playSound(null, near.getX(), near.getY(), near.getZ(), SoundEvents.GENERIC_EXTINGUISH_FIRE, near.getSoundSource(), 0.5F, 1.8F + 0.4F * near.getRandom().nextFloat());
        }
    }

    /** Whether these feet leave a field as it is. */
    public static boolean spares(Entity entity) {
        return entity instanceof LivingEntity living && Piece.BOOTS.isWornBy(living);
    }
}
