package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LongJumpToRandomPos<E extends Mob> extends Behavior<E> {
    protected static final int FIND_JUMP_TRIES = 20;
    private static final int PREPARE_JUMP_DURATION = 40;
    protected static final int MIN_PATHFIND_DISTANCE_TO_VALID_JUMP = 8;
    private static final int TIME_OUT_DURATION = 200;
    private static final List<Integer> ALLOWED_ANGLES = Lists.newArrayList(65, 70, 75, 80);
    private final UniformInt timeBetweenLongJumps;
    protected final int maxLongJumpHeight;
    protected final int maxLongJumpWidth;
    protected final float maxJumpVelocity;
    protected List<LongJumpToRandomPos.PossibleJump> jumpCandidates = Lists.newArrayList();
    protected Optional<Vec3> initialPosition = Optional.empty();
    @Nullable
    protected Vec3 chosenJump;
    protected int findJumpTries;
    protected long prepareJumpStart;
    private Function<E, SoundEvent> getJumpSound;
    private final Predicate<BlockState> acceptableLandingSpot;

    public LongJumpToRandomPos(
        UniformInt timeBetweenLongJumps, int maxLongJumpHeight, int maxLongJumpWidth, float maxJumpVelocity, Function<E, SoundEvent> getJumpSound
    ) {
        this(timeBetweenLongJumps, maxLongJumpHeight, maxLongJumpWidth, maxJumpVelocity, getJumpSound, blockState -> false);
    }

    public LongJumpToRandomPos(
        UniformInt timeBetweenLongJumps,
        int maxLongJumpHeight,
        int maxLongJumpWidth,
        float maxJumpVelocity,
        Function<E, SoundEvent> getJumpSound,
        Predicate<BlockState> acceptableLandingSpot
    ) {
        super(
            ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET,
                MemoryStatus.REGISTERED,
                MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS,
                MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.LONG_JUMP_MID_JUMP,
                MemoryStatus.VALUE_ABSENT
            ),
            200
        );
        this.timeBetweenLongJumps = timeBetweenLongJumps;
        this.maxLongJumpHeight = maxLongJumpHeight;
        this.maxLongJumpWidth = maxLongJumpWidth;
        this.maxJumpVelocity = maxJumpVelocity;
        this.getJumpSound = getJumpSound;
        this.acceptableLandingSpot = acceptableLandingSpot;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, Mob owner) {
        boolean bl = owner.isOnGround() && !owner.isInWater() && !owner.isInLava() && !level.getBlockState(owner.blockPosition()).is(Blocks.HONEY_BLOCK);
        if (!bl) {
            owner.getBrain().setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, this.timeBetweenLongJumps.sample(level.random) / 2);
        }

        return bl;
    }

    protected boolean canStillUse(ServerLevel level, Mob entity, long gameTime) {
        boolean bl = this.initialPosition.isPresent()
            && this.initialPosition.get().equals(entity.position())
            && this.findJumpTries > 0
            && !entity.isInWaterOrBubble()
            && (this.chosenJump != null || !this.jumpCandidates.isEmpty());
        if (!bl && entity.getBrain().getMemory(MemoryModuleType.LONG_JUMP_MID_JUMP).isEmpty()) {
            entity.getBrain().setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, this.timeBetweenLongJumps.sample(level.random) / 2);
            entity.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        }

        return bl;
    }

    protected void start(ServerLevel level, E entity, long gameTime) {
        this.chosenJump = null;
        this.findJumpTries = 20;
        this.initialPosition = Optional.of(entity.position());
        BlockPos blockPos = entity.blockPosition();
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        this.jumpCandidates = BlockPos.betweenClosedStream(
                i - this.maxLongJumpWidth,
                j - this.maxLongJumpHeight,
                k - this.maxLongJumpWidth,
                i + this.maxLongJumpWidth,
                j + this.maxLongJumpHeight,
                k + this.maxLongJumpWidth
            )
            .filter(blockPos2 -> !blockPos2.equals(blockPos))
            .map(blockPos2 -> new LongJumpToRandomPos.PossibleJump(blockPos2.immutable(), Mth.ceil(blockPos.distSqr(blockPos2))))
            .collect(Collectors.toCollection(Lists::newArrayList));
    }

    protected void tick(ServerLevel level, E owner, long gameTime) {
        if (this.chosenJump != null) {
            if (gameTime - this.prepareJumpStart >= 40L) {
                owner.setYRot(owner.yBodyRot);
                owner.setDiscardFriction(true);
                double d = this.chosenJump.length();
                double e = d + owner.getJumpBoostPower();
                owner.setDeltaMovement(this.chosenJump.scale(e / d));
                owner.getBrain().setMemory(MemoryModuleType.LONG_JUMP_MID_JUMP, true);
                level.playSound(null, owner, this.getJumpSound.apply(owner), SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
        } else {
            this.findJumpTries--;
            this.pickCandidate(level, owner, gameTime);
        }
    }

    protected void pickCandidate(ServerLevel level, E entity, long prepareJumpStart) {
        while (!this.jumpCandidates.isEmpty()) {
            Optional<LongJumpToRandomPos.PossibleJump> optional = this.getJumpCandidate(level);
            if (!optional.isEmpty()) {
                LongJumpToRandomPos.PossibleJump possibleJump = optional.get();
                BlockPos blockPos = possibleJump.getJumpTarget();
                if (this.isAcceptableLandingPosition(level, entity, blockPos)) {
                    Vec3 vec3 = Vec3.atCenterOf(blockPos);
                    Vec3 vec32 = this.calculateOptimalJumpVector(entity, vec3);
                    if (vec32 != null) {
                        entity.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(blockPos));
                        PathNavigation pathNavigation = entity.getNavigation();
                        Path path = pathNavigation.createPath(blockPos, 0, 8);
                        if (path == null || !path.canReach()) {
                            this.chosenJump = vec32;
                            this.prepareJumpStart = prepareJumpStart;
                            return;
                        }
                    }
                }
            }
        }
    }

    protected Optional<LongJumpToRandomPos.PossibleJump> getJumpCandidate(ServerLevel level) {
        Optional<LongJumpToRandomPos.PossibleJump> optional = WeightedRandom.getRandomItem(level.random, this.jumpCandidates);
        optional.ifPresent(this.jumpCandidates::remove);
        return optional;
    }

    protected boolean isAcceptableLandingPosition(ServerLevel level, E entity, BlockPos pos) {
        BlockPos blockPos = entity.blockPosition();
        int i = blockPos.getX();
        int j = blockPos.getZ();
        if (i == pos.getX() && j == pos.getZ()) {
            return false;
        } else {
            return !entity.getNavigation().isStableDestination(pos) && !this.acceptableLandingSpot.test(level.getBlockState(pos.below()))
                ? false
                : entity.getPathfindingMalus(WalkNodeEvaluator.getBlockPathTypeStatic(entity.level, pos.mutable())) == 0.0F;
        }
    }

    @Nullable
    protected Vec3 calculateOptimalJumpVector(Mob mob, Vec3 vec3) {
        List<Integer> list = Lists.newArrayList(ALLOWED_ANGLES);
        Collections.shuffle(list);

        for (int i : list) {
            Vec3 vec32 = this.calculateJumpVectorForAngle(mob, vec3, i);
            if (vec32 != null) {
                return vec32;
            }
        }

        return null;
    }

    @Nullable
    private Vec3 calculateJumpVectorForAngle(Mob mob, Vec3 vec3, int i) {
        Vec3 vec32 = mob.position();
        Vec3 vec33 = new Vec3(vec3.x - vec32.x, 0.0, vec3.z - vec32.z).normalize().scale(0.5);
        vec3 = vec3.subtract(vec33);
        Vec3 vec34 = vec3.subtract(vec32);
        float f = i * (float) Math.PI / 180.0F;
        double d = Math.atan2(vec34.z, vec34.x);
        double e = vec34.subtract(0.0, vec34.y, 0.0).lengthSqr();
        double g = Math.sqrt(e);
        double h = vec34.y;
        double j = Math.sin(2.0F * f);
        double k = 0.08;
        double l = Math.pow(Math.cos(f), 2.0);
        double m = Math.sin(f);
        double n = Math.cos(f);
        double o = Math.sin(d);
        double p = Math.cos(d);
        double q = e * 0.08 / (g * j - 2.0 * h * l);
        if (q < 0.0) {
            return null;
        }

        double r = Math.sqrt(q);
        if (r > this.maxJumpVelocity) {
            return null;
        }

        double s = r * n;
        double t = r * m;
        int u = Mth.ceil(g / s) * 2;
        double v = 0.0;
        Vec3 vec35 = null;

        for (int w = 0; w < u - 1; w++) {
            v += g / u;
            double x = m / n * v - Math.pow(v, 2.0) * 0.08 / (2.0 * q * Math.pow(n, 2.0));
            double y = v * p;
            double z = v * o;
            Vec3 vec36 = new Vec3(vec32.x + y, vec32.y + x, vec32.z + z);
            if (vec35 != null && !this.isClearTransition(mob, vec35, vec36)) {
                return null;
            }

            vec35 = vec36;
        }

        return new Vec3(s * p, t, s * o).scale(0.95F);
    }

    private boolean isClearTransition(Mob mob, Vec3 vec3, Vec3 vec32) {
        EntityDimensions entityDimensions = mob.getDimensions(Pose.LONG_JUMPING);
        Vec3 vec33 = vec32.subtract(vec3);
        double d = Math.min(entityDimensions.width, entityDimensions.height);
        int i = Mth.ceil(vec33.length() / d);
        Vec3 vec34 = vec33.normalize();
        Vec3 vec35 = vec3;

        for (int j = 0; j < i; j++) {
            vec35 = j == i - 1 ? vec32 : vec35.add(vec34.scale(d * 0.9F));
            AABB aABB = entityDimensions.makeBoundingBox(vec35);
            if (!mob.level.noCollision(mob, aABB)) {
                return false;
            }
        }

        return true;
    }

    public static class PossibleJump extends WeightedEntry.IntrusiveBase {
        private final BlockPos jumpTarget;

        public PossibleJump(BlockPos jumpTarget, int weight) {
            super(weight);
            this.jumpTarget = jumpTarget;
        }

        public BlockPos getJumpTarget() {
            return this.jumpTarget;
        }
    }
}

