package io.github.loaflover.brollies;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Grown villagers sit down in a deck chair once around midday, and go under parasols and awnings when it rains.
 * Work, trade, love, fear, raids and bed all come first. A villager in a chair just stands on the seat, held there while
 * this runs, and is drawn sitting. So there is nothing to be saved, and nothing left behind if the mod goes.
 */
public class Relax extends Behavior<Villager> {
    private static final int NOON_FROM = 5500, NOON_TO = 7500;
    private static final int SIT_MIN = 400, SIT_MAX = 900;
    /** In the rain. While there is work to do they only stay for a moment, and then go out again for longer than that. */
    private static final int DRY = 1200, DRY_PAUSE = 300, DRY_AT_WORK = 250, DRY_AT_WORK_PAUSE = 1000;
    /** Who has not been at the workplace for this long has something to catch up on. */
    private static final int WORKED = 3000;
    private static final int WALK = 400;
    private static final int CHAIRS = 24, CANOPIES = 16, UP = 5;
    private static final int PLACES = 3;
    private static final float SPEED = 0.5F;
    private static final double SEAT = 7 / 16.0;

    /** What a villager remembers about this. Only the server asks. */
    private static final class Mind {
        long next;
        long day = -1;
        /** The chair, or the block to stand on. */
        BlockPos place;
        /** Where to walk to: beside the chair, or the place itself. */
        BlockPos goal;
        boolean chair;
        /** Work, meeting and leisure each have their own of this behaviour. One at a time. */
        Relax by;
    }

    private static final Map<Villager, Mind> MINDS = new WeakHashMap<>();

    private Mind mind;
    private long end;
    private boolean there;
    private boolean noon;

    public Relax() {
        // From 26.1 on a villager only remembers what one of its behaviours asks for, and no other asks for this.
        super(ImmutableMap.of(MemoryModuleType.LAST_WORKED_AT_POI, MemoryStatus.REGISTERED), Integer.MAX_VALUE - 1);
    }

    private static boolean free(Villager villager) {
        var brain = villager.getBrain();
        return Switch.VILLAGERS_RELAX.isOn(villager.level()) && !villager.isBaby() && !villager.isSleeping() && !villager.isPassenger() && !villager.isLeashed()
                && !villager.isInWater() && villager.hurtTime == 0
                && (brain.isActive(Activity.WORK) || brain.isActive(Activity.IDLE) || brain.isActive(Activity.MEET))
                && !brain.hasMemoryValue(MemoryModuleType.BREED_TARGET);
    }

    /** From 26.1 on, the game stops when asked for something that this villager has no use for. */
    private static <T> Optional<T> memory(Villager villager, MemoryModuleType<T> type) {
        var brain = villager.getBrain();
        return brain.hasMemoryValue(type) ? brain.getMemory(type) : Optional.empty();
    }

    private static boolean hasWork(Villager villager, long now) {
        var brain = villager.getBrain();
        if (!brain.isActive(Activity.WORK)) return false;
        long worked = memory(villager, MemoryModuleType.LAST_WORKED_AT_POI).orElse(-1L);
        return worked < 0 || now - worked > WORKED
                || memory(villager, MemoryModuleType.JOB_SITE).map(site -> site.pos().closerToCenterThan(villager.position(), 1.73)).orElse(false);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager villager) {
        long now = level.getGameTime();
        mind = MINDS.computeIfAbsent(villager, v -> new Mind());
        if (mind.next == 0) mind.next = now + villager.getRandom().nextInt(100);
        if (now < mind.next || mind.by != null && mind.by.getStatus() == Status.RUNNING) return false;
        mind.next = now + 100 + villager.getRandom().nextInt(100);
        if (!free(villager) || villager.isTrading() || !villager.onGround() || hasWork(villager, now)) return false;
        noon = false;
        if (level.isRaining()) {
            BlockPos here = villager.blockPosition();
            boolean covered = Shelter.covers(level, here) && !SeekShelterGoal.isWet(level, here);
            if (!covered && !SeekShelterGoal.isWet(level, here)) return false;
            List<BlockPos> dry = chairs(level, villager, true);
            if (choose(villager, dry, true)) return true;
            if (covered) return take(here, here, false);
            dry = SeekShelterGoal.dry(level, here, CANOPIES, true);
            dry.removeIf(place -> !level.getBlockState(place.above()).getCollisionShape(level, place.above()).isEmpty());
            return choose(villager, dry, false);
        }
        long time = level.getDayTime();
        if (time % 24000 < NOON_FROM || time % 24000 > NOON_TO || mind.day == time / 24000) return false;
        noon = choose(villager, chairs(level, villager, false), true);
        return noon;
    }

    private boolean take(BlockPos place, BlockPos goal, boolean chair) {
        mind.place = place;
        mind.goal = goal;
        mind.chair = chair;
        return true;
    }

    /** The nearest few that nobody else is at or on the way to, and only if there is a way. */
    private boolean choose(Villager villager, List<BlockPos> places, boolean chair) {
        places.sort(Comparator.comparingDouble(p -> p.distSqr(villager.blockPosition())));
        Map<BlockPos, BlockPos> goals = new HashMap<>();
        List<BlockPos> chosen = new ArrayList<>();
        for (BlockPos place : places) {
            if (chosen.size() == PLACES) break;
            if (taken(villager, place, chair) || chosen.stream().anyMatch(o -> !chair && o.distManhattan(place) < 2)) continue;
            chosen.add(place);
            if (!chair) goals.put(place, place);
            else for (Direction side : Direction.Plane.HORIZONTAL) {
                for (int y = 0; y >= -1; y--) {
                    BlockPos beside = place.relative(side).above(y);
                    if (!SeekShelterGoal.canStand(villager.level(), beside)) continue;
                    goals.put(beside, place);
                    break;
                }
            }
        }
        if (goals.isEmpty()) return false;
        Path way = villager.getNavigation().createPath(goals.keySet(), 0);
        if (way == null || !way.canReach()) {
            mind.next += DRY_PAUSE;
            return false;
        }
        BlockPos place = goals.get(way.getTarget());
        return place != null && take(place, way.getTarget(), chair);
    }

    private static boolean taken(Villager villager, BlockPos place, boolean chair) {
        for (Map.Entry<Villager, Mind> other : MINDS.entrySet()) {
            Villager who = other.getKey();
            if (who != villager && place.equals(other.getValue().place) && who.isAlive() && who.level() == villager.level()) return true;
        }
        return chair && SeatEntityBase.taken(villager.level(), place, null)
                || !villager.level().getEntitiesOfClass(LivingEntity.class, new AABB(place).deflate(0.2), e -> e != villager && e.isAlive()).isEmpty();
    }

    /** Deck chairs near by with room above. Only parts of the world that have one in them are looked through. */
    private static List<BlockPos> chairs(ServerLevel level, Villager villager, boolean mustBeDry) {
        List<BlockPos> out = new ArrayList<>();
        BlockPos middle = villager.blockPosition();
        for (int x = SectionPos.blockToSectionCoord(middle.getX() - CHAIRS); x <= SectionPos.blockToSectionCoord(middle.getX() + CHAIRS); x++) {
            for (int z = SectionPos.blockToSectionCoord(middle.getZ() - CHAIRS); z <= SectionPos.blockToSectionCoord(middle.getZ() + CHAIRS); z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                int last = -1;
                for (int up = -UP; up <= UP; up += UP) {
                    int index = level.getSectionIndex(middle.getY() + up);
                    if (index == last || index < 0 || index >= chunk.getSections().length) continue;
                    last = index;
                    LevelChunkSection section = chunk.getSection(index);
                    if (section.hasOnlyAir() || !section.maybeHas(state -> state.getBlock() instanceof DeckChairBlock)) continue;
                    BlockPos corner = new BlockPos(x << 4, SectionPos.sectionToBlockCoord(level.getSectionYFromSectionIndex(index)), z << 4);
                    for (int i = 0; i < 4096; i++) {
                        if (!(section.getBlockState(i & 15, i >> 8, i >> 4 & 15).getBlock() instanceof DeckChairBlock)) continue;
                        BlockPos pos = corner.offset(i & 15, i >> 8, i >> 4 & 15);
                        if (Math.abs(pos.getY() - middle.getY()) > UP || pos.distSqr(middle) > CHAIRS * CHAIRS
                                || !level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) continue;
                        if (mustBeDry && isWetChair(level, pos)) continue;
                        out.add(pos);
                    }
                }
            }
        }
        return out;
    }

    /** No rain falls in the block of the chair itself, so this asks above it. A parasol may start right there. */
    private static boolean isWetChair(Level level, BlockPos chair) {
        return level.isRainingAt(chair.above()) && !Shelter.covers(level, chair);
    }

    @Override
    protected void start(ServerLevel level, Villager villager, long now) {
        mind.by = this;
        there = false;
        end = now + WALK;
        go(villager);
    }

    private void go(Villager villager) {
        var brain = villager.getBrain();
        if (memory(villager, MemoryModuleType.WALK_TARGET).map(to -> to.getTarget().currentBlockPosition().equals(mind.goal)).orElse(false)) return;
        brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new BlockPosTracker(mind.goal), SPEED, 0));
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Villager villager, long now) {
        if (!free(villager)) return false;
        // Nobody is sent away in the middle of a bargain.
        if (villager.isTrading()) return there;
        if (now > end) return false;
        if (noon == level.isRaining()) return false;
        if (mind.chair) {
            if (!(level.getBlockState(mind.place).getBlock() instanceof DeckChairBlock) || SeatEntityBase.taken(level, mind.place, null)) return false;
            // Pushed or carried off, or a player has asked for the seat.
            if (there && !villager.blockPosition().equals(mind.place)) return false;
        }
        return noon || !(mind.chair ? isWetChair(level, mind.place) : SeekShelterGoal.isWet(level, mind.place));
    }

    @Override
    protected void tick(ServerLevel level, Villager villager, long now) {
        if (!there) {
            double reach = mind.chair ? 1.5 : 0.6;
            if (villager.position().distanceToSqr(Vec3.atBottomCenterOf(mind.place)) > reach * reach) {
                go(villager);
                return;
            }
            there = true;
            boolean work = villager.getBrain().isActive(Activity.WORK);
            end = now + (noon ? Mth.nextInt(villager.getRandom(), SIT_MIN, SIT_MAX) : work ? DRY_AT_WORK : DRY);
            if (noon) mind.day = level.getDayTime() / 24000;
        }
        if (!mind.chair && !villager.blockPosition().equals(mind.place) && SeekShelterGoal.isWet(level, villager.blockPosition())) {
            go(villager); // somebody pushed them out into the rain
            return;
        }
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        villager.getNavigation().stop();
        if (!mind.chair) return;
        double x = mind.place.getX() + 0.5, y = mind.place.getY() + SEAT, z = mind.place.getZ() + 0.5;
        if (villager.position().distanceToSqr(x, y, z) > 1.0E-6) villager.setPos(x, y, z);
        villager.setDeltaMovement(0, villager.getDeltaMovement().y, 0);
        // The last step of the way here is still to be made, and would take them up onto the back of the chair.
        villager.getMoveControl().setWantedPosition(x, y, z, 0);
    }

    @Override
    protected void stop(ServerLevel level, Villager villager, long now) {
        boolean work = villager.getBrain().isActive(Activity.WORK);
        mind.next = now + (noon || !there ? DRY_PAUSE : work ? DRY_AT_WORK_PAUSE : DRY_PAUSE);
        mind.place = null;
        mind.by = null;
        if (there && mind.chair) getUp(villager);
    }

    /** Which way somebody who sits here looks, or null when this villager does not sit. Both sides can tell. */
    public static Direction sits(LivingEntity villager) {
        double x = villager.getX() - Mth.floor(villager.getX()) - 0.5, z = villager.getZ() - Mth.floor(villager.getZ()) - 0.5;
        if (Math.abs(x) > 0.02 || Math.abs(z) > 0.02 || Math.abs(villager.getY() - Mth.floor(villager.getY()) - SEAT) > 0.02
                || villager.isBaby() || villager.isSleeping()) return null;
        // Somebody on the way across it.
        if (Math.abs(villager.getX() - villager.xo) > 0.01 || Math.abs(villager.getZ() - villager.zo) > 0.01) return null;
        BlockState state = villager.level().getBlockState(villager.blockPosition());
        return state.getBlock() instanceof DeckChairBlock chair ? chair.view(state) : null;
    }

    /** They look where the chair looks, and only turn their head. */
    public static void face(Villager villager) {
        Direction view = sits(villager);
        if (view != null) villager.setYBodyRot(view.toYRot());
    }

    private static void getUp(Villager villager) {
        if (sits(villager) == null) return;
        BlockPos chair = villager.blockPosition();
        Vec3 to = SeatEntityBase.beside(villager, villager.level(), chair);
        villager.setPos(to.x, to.y, to.z);
    }

    /** A player wants to sit here. */
    static void makeRoom(Level level, BlockPos chair) {
        for (Villager villager : level.getEntitiesOfClass(Villager.class, new AABB(chair))) getUp(villager);
    }
}
