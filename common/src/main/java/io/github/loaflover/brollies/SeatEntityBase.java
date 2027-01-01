package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Nothing to see: it holds a player on a towel or a chair, and is gone when they get up or the block is.
 * It is saved together with the player, so they still sit there when they come back.
 */
public abstract class SeatEntityBase extends Entity {
    /** How far to either side somebody can look, as in a boat. */
    private static final float TURN = 105;

    protected SeatEntityBase(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** One seat, one player. Whoever comes second stays standing. */
    static void sit(Level level, BlockPos pos, Player player) {
        if (!(level.getBlockState(pos).getBlock() instanceof Seat) || taken(level, pos, null)) return;
        Relax.makeRoom(level, pos);
        SeatEntity seat = new SeatEntity(Content.seatEntity, level);
        seat.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        level.addFreshEntity(seat);
        if (!player.startRiding(seat)) seat.discard();
    }

    static boolean taken(Level level, BlockPos pos, Entity except) {
        // A seat has no size, so one on the very edge of the box would be missed.
        return !level.getEntitiesOfClass(SeatEntityBase.class, new AABB(pos).inflate(0.5), s -> s != except && s.blockPosition().equals(pos) && s.isVehicle()).isEmpty();
    }

    /** Whether somebody lies on a towel, and which way their head is. Null for everybody else. */
    public static Direction lies(Entity entity) {
        if (!(entity.getVehicle() instanceof SeatEntityBase seat)) return null;
        BlockState state = seat.state();
        return state.getBlock() instanceof Seat block && block.lying() ? block.view(state).getOpposite() : null;
    }

    private BlockState state() {
        return level().getBlockState(blockPosition());
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        // Someone else may have sat down while this player was offline.
        boolean late = tickCount <= 2 && taken(level(), blockPosition(), this);
        if (isVehicle() && !late && state().getBlock() instanceof Seat) return;
        ejectPassengers();
        discard();
    }

    @Override
    protected void positionRider(Entity rider, MoveFunction move) {
        if (!hasPassenger(rider)) return;
        BlockState state = state();
        if (!(state.getBlock() instanceof Seat seat)) {
            move.accept(rider, getX(), getY(), getZ());
            return;
        }
        Direction view = seat.view(state);
        move.accept(rider, getX() - view.getStepX() * seat.back(), getY() + seat.height(), getZ() - view.getStepZ() * seat.back());
        rider.setYBodyRot(view.toYRot());
    }

    /** They sit down to look out from the seat, not at it. */
    @Override
    protected void addPassenger(Entity rider) {
        super.addPassenger(rider);
        BlockState state = state();
        if (!(state.getBlock() instanceof Seat seat)) return;
        // The game has just made them stand, in everybody's game, and would only tell the others about a pose that has changed since.
        if (seat.lying()) rider.setPose(Pose.SLEEPING);
        float yaw = seat.view(state).toYRot();
        rider.setYRot(yaw);
        rider.yRotO = yaw;
        rider.setYHeadRot(yaw);
        rider.setYBodyRot(yaw);
    }

    @Override
    public void onPassengerTurned(Entity rider) {
        BlockState state = state();
        if (!(state.getBlock() instanceof Seat seat)) return;
        float away = Mth.wrapDegrees(rider.getYRot() - seat.view(state).toYRot());
        float off = Math.max(-TURN, Math.min(TURN, away)) - away;
        rider.yRotO += off;
        rider.setYRot(rider.getYRot() + off);
        rider.setYHeadRot(rider.getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity rider) {
        return beside(rider, level(), blockPosition());
    }

    /** In front of a chair, or on the towel itself. Otherwise wherever there is room next to it. */
    static Vec3 beside(LivingEntity rider, Level level, BlockPos middle) {
        BlockPos pos = middle;
        BlockState state = level.getBlockState(middle);
        Direction front = Direction.NORTH;
        if (state.getBlock() instanceof Seat seat) {
            front = seat.view(state);
            if (!seat.lying()) pos = pos.relative(front);
        }
        for (BlockPos place : new BlockPos[]{pos, middle.relative(front), middle.relative(front.getClockWise()), middle.relative(front.getCounterClockWise()), middle.relative(front.getOpposite())}) {
            for (int up : new int[]{0, 1, -1}) {
                Vec3 free = DismountHelper.findSafeDismountLocation(rider.getType(), level, place.above(up), false);
                if (free != null) return free;
            }
        }
        return new Vec3(middle.getX() + 0.5, middle.getY() + 1, middle.getZ() + 0.5);
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }
}
