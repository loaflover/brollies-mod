package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Cats and wolves do not like rain. They go to a dry spot beside their owner, also under the umbrella in the owner's hand,
 * or else to the nearest dry place they can walk to, and wait there. Sitting, fighting, breeding, a lead, and an owner
 * who walks away all come first.
 */
public class SeekShelterGoal extends Goal {
    private static final double SPEED = 1.15;
    /** How far to look around, and how far up and down. */
    private static final int REACH = 10;
    private static final int UP = 3;
    /** Pets follow an owner who is ten blocks away, so a dry place further off than this would have them walk to and fro. */
    private static final double OWNER = 8;
    /** How many places one search tries to find a way to. They are not next to each other. */
    private static final int PLACES = 8;
    private static final int WAYS = 3;
    private static final int AGAIN = 40;
    private static final int GIVE_UP = 200;
    /** With their owner near things change all the time, and the way is short. */
    private static final int GIVE_UP_NEAR_OWNER = 60;
    private static final int TRIES = 3;
    /** Dry this long, and a place counts as a good one. */
    private static final int SETTLED = 100;
    /** Who waits at which place, or is on the way there, so that two do not push each other out of it. Only the server asks. */
    private static final Map<TamableAnimal, BlockPos> PLACES_TAKEN = new WeakHashMap<>();

    private final TamableAnimal pet;
    private Path path;
    private int next;
    private int failed;
    private int dry;

    public SeekShelterGoal(TamableAnimal pet) {
        this.pet = pet;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    private boolean free() {
        return pet.level().isRaining() && Switch.PETS_SHELTER.isOn(pet.level()) && !pet.isOrderedToSit() && !pet.isInSittingPose() && !pet.isLeashed() && !pet.isPassenger() && !pet.isVehicle()
                && pet.getTarget() == null && !pet.isInLove() && !pet.isInWater() && !PetCoat.isWorn(pet);
    }

    /** Rain falls here, and nothing of ours is in the way. */
    public static boolean isWet(Level level, BlockPos pos) {
        return level.isRainingAt(pos) && !Shelter.covers(level, pos);
    }

    /** On a chest, a slab or a field the feet are still inside that block, where no rain falls, so the head counts too. */
    private boolean isWet() {
        BlockPos feet = pet.blockPosition();
        return isWet(pet.level(), feet) || isWet(pet.level(), BlockPos.containing(pet.getX(), pet.getBoundingBox().maxY, pet.getZ()));
    }

    @Override
    public boolean canUse() {
        if (pet.tickCount < next) return false;
        next = pet.tickCount + AGAIN + pet.getRandom().nextInt(AGAIN);
        if (!free() || !pet.onGround()) return false;
        path = null;
        if (!isWet()) return rainIsNear();
        path = search();
        if (path == null) next = pet.tickCount + pause() + pet.getRandom().nextInt(AGAIN);
        return path != null;
    }

    /** Whether a few steps would take them out into it. In a cave they need not care about the weather. */
    private boolean rainIsNear() {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos out = pet.blockPosition().relative(side, 3);
            int ground = pet.level().getHeight(Heightmap.Types.MOTION_BLOCKING, out.getX(), out.getZ());
            if (Math.abs(ground - out.getY()) <= UP && isWet(pet.level(), new BlockPos(out.getX(), ground, out.getZ()))) return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return failed < TRIES && free();
    }

    @Override
    public void start() {
        failed = dry = 0;
        if (path == null) pet.getNavigation().stop();
        else go();
        next = pet.tickCount + 10;
    }

    @Override
    public void stop() {
        pet.getNavigation().stop();
        next = pet.tickCount + (failed >= TRIES ? pause() : AGAIN);
        path = null;
        PLACES_TAKEN.remove(pet);
    }

    @Override
    public void tick() {
        if (pet.tickCount < next) return;
        next = pet.tickCount + 10;
        // An umbrella in a hand moves, so on the way there they look again now and then.
        boolean there = pet.getNavigation().isDone();
        if (!there && (path == null || !isWet(pet.level(), path.getTarget()))) return;
        if (there && !isWet()) {
            dry += 10;
            if (dry >= SETTLED) failed = 0;
            return;
        }
        dry = 0;
        BlockPos before = path == null ? null : path.getTarget();
        PLACES_TAKEN.remove(pet);
        path = search();
        if (path != null) go();
        // Not when the umbrella has moved on, which is nobody's fault.
        if (path == null || path.getTarget().equals(before)) failed++;
    }

    private void go() {
        PLACES_TAKEN.put(pet, path.getTarget());
        pet.getNavigation().moveTo(path, SPEED);
    }

    private int pause() {
        LivingEntity owner = pet.getOwner();
        return owner != null && pet.distanceToSqr(owner) < REACH * REACH ? GIVE_UP_NEAR_OWNER : GIVE_UP;
    }

    private Path search() {
        Player owner = pet.getOwner() instanceof Player player && !player.isSpectator() && player.level() == pet.level() ? player : null;
        if (owner != null) {
            if (pet.distanceToSqr(owner) > REACH * REACH) return null;
            Path beside = walk(beside(owner));
            if (beside != null) return beside;
        }
        return walk(around(owner == null ? pet.blockPosition() : owner.blockPosition(), owner));
    }

    private Path walk(List<BlockPos> places) {
        if (places.isEmpty()) return null;
        Set<BlockPos> goals = new HashSet<>(places);
        for (int i = 0; i < WAYS && !goals.isEmpty(); i++) {
            Path found = pet.getNavigation().createPath(goals, 0);
            if (found == null || found.canReach()) return found;
            // Looking for a way to a parasol behind a fence uses up the whole search, so try the others without it.
            BlockPos closed = found.getTarget();
            goals.removeIf(place -> place.distManhattan(closed) <= 4);
        }
        return null;
    }

    /** The dry blocks right beside the owner: not in front of their feet, and not on top of them. */
    private List<BlockPos> beside(Player owner) {
        List<BlockPos> out = new ArrayList<>();
        BlockPos feet = owner.blockPosition();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos place = stand(feet.offset(x, 0, z), 1);
                if (place == null || flatDistance(place, owner) < 0.7 || isWet(owner.level(), place) || isTaken(place)) continue;
                out.add(place);
            }
        }
        if (out.size() < 2) return out;
        Vec3 look = Vec3.directionFromRotation(0, owner.getYRot());
        List<BlockPos> behind = out.stream().filter(p -> look.x * (p.getX() + 0.5 - owner.getX()) + look.z * (p.getZ() + 0.5 - owner.getZ()) < 0.6).toList();
        return behind.isEmpty() ? out : behind;
    }

    private static double flatDistance(BlockPos place, Entity from) {
        double x = place.getX() + 0.5 - from.getX(), z = place.getZ() + 0.5 - from.getZ();
        return Math.sqrt(x * x + z * z);
    }

    /** Dry places from near to far. */
    private List<BlockPos> around(BlockPos middle, Player owner) {
        List<BlockPos> dry = dry(pet.level(), middle, owner == null ? REACH : (int) OWNER, false);
        dry.sort(Comparator.comparingDouble(p -> p.distSqr(pet.blockPosition())));
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos place : dry) {
            if (out.size() == PLACES) break;
            if (owner != null && flatDistance(place, owner) < 0.7 || out.stream().anyMatch(o -> o.distManhattan(place) < 2) || isTaken(place)) continue;
            out.add(place);
        }
        return out;
    }

    /** The height map says what lies open to the sky, so few blocks have to be looked at. */
    static List<BlockPos> dry(Level level, BlockPos middle, int reach, boolean canopiesOnly) {
        List<BlockPos> dry = new ArrayList<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int wide = 2 * reach + 3;
        boolean[] canopy = new boolean[wide * wide];
        int[] sky = new int[wide * wide];
        for (int i = 0; i < sky.length; i++) {
            int x = middle.getX() - reach - 1 + i % wide, z = middle.getZ() - reach - 1 + i / wide;
            sky[i] = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            canopy[i] = Shelter.isCanopy(level.getBlockState(pos.set(x, sky[i] - 1, z)));
        }
        for (int i = 0; i < sky.length; i++) {
            int across = i % wide, along = i / wide;
            if (across == 0 || along == 0 || across == wide - 1 || along == wide - 1) continue;
            boolean below = false;
            for (int k = 0; k < 9 && !below; k++) below = canopy[i + k % 3 - 1 + (k / 3 - 1) * wide];
            if (canopiesOnly && !below) continue;
            // Somewhere under a block, or out in the open but close to a canopy.
            int top = below ? middle.getY() + UP : Math.min(middle.getY() + UP, sky[i] - 1);
            for (int y = top; y >= middle.getY() - UP; y--) {
                pos.set(middle.getX() - reach - 1 + across, y, middle.getZ() - reach - 1 + along);
                if (!canStand(level, pos)) continue;
                if (canopiesOnly ? Shelter.covers(level, pos) : !below || !isWet(level, pos)) dry.add(pos.immutable());
                break;
            }
        }
        return dry;
    }

    private BlockPos stand(BlockPos from, int reach) {
        for (int y = reach; y >= -reach; y--) {
            BlockPos place = from.above(y);
            if (canStand(pet.level(), place)) return place;
        }
        return null;
    }

    /** Room for a small animal, and something to stand on. Whether that is a good idea is for the path finder to say. */
    static boolean canStand(Level level, BlockPos pos) {
        BlockState here = level.getBlockState(pos);
        if (!here.getFluidState().isEmpty() || !isLow(here.getCollisionShape(level, pos))) return false;
        BlockPos below = pos.below();
        VoxelShape ground = level.getBlockState(below).getCollisionShape(level, below);
        return !ground.isEmpty() && ground.max(Direction.Axis.Y) <= 1 && ground.max(Direction.Axis.Y) > 0.4;
    }

    /** A carpet or a towel is no obstacle. */
    private static boolean isLow(VoxelShape shape) {
        return shape.isEmpty() || shape.max(Direction.Axis.Y) < 0.2;
    }

    private boolean isTaken(BlockPos place) {
        for (Map.Entry<TamableAnimal, BlockPos> other : PLACES_TAKEN.entrySet()) {
            TamableAnimal who = other.getKey();
            if (who != pet && who.isAlive() && who.level() == pet.level() && other.getValue().equals(place)) return true;
        }
        return !pet.level().getEntitiesOfClass(Animal.class, new AABB(place).deflate(0.2), a -> a != pet && a.isAlive()).isEmpty();
    }
}
