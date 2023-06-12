package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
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
    private final Function<E, SoundEvent> getJumpSound;
    private final BiPredicate<E, BlockPos> acceptableLandingSpot;

    public LongJumpToRandomPos(
        UniformInt timeBetweenLongJumps, int maxLongJumpHeight, int maxLongJumpWidth, float maxJumpVelocity, Function<E, SoundEvent> getJumpSound
    ) {
        this(timeBetweenLongJumps, maxLongJumpHeight, maxLongJumpWidth, maxJumpVelocity, getJumpSound, LongJumpToRandomPos::defaultAcceptableLandingSpot);
    }

    public static <E extends Mob> boolean defaultAcceptableLandingSpot(E mob, BlockPos pos) {
        Level level = mob.level();
        BlockPos blockPos = pos.below();
        return level.getBlockState(blockPos).isSolidRender(level, blockPos)
            && mob.getPathfindingMalus(WalkNodeEvaluator.getBlockPathTypeStatic(level, pos.mutable())) == 0.0F;
    }

    public LongJumpToRandomPos(
        UniformInt timeBetweenLongJumps,
        int maxLongJumpHeight,
        int maxLongJumpWidth,
        float maxJumpVelocity,
        Function<E, SoundEvent> getJumpSound,
        BiPredicate<E, BlockPos> acceptableLandingSpot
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
        boolean bl = owner.onGround() && !owner.isInWater() && !owner.isInLava() && !level.getBlockState(owner.blockPosition()).is(Blocks.HONEY_BLOCK);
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

    private boolean isAcceptableLandingPosition(ServerLevel level, E entity, BlockPos pos) {
        BlockPos blockPos = entity.blockPosition();
        int i = blockPos.getX();
        int j = blockPos.getZ();
        return i == pos.getX() && j == pos.getZ() ? false : this.acceptableLandingSpot.test(entity, pos);
    }

    @Nullable
    protected Vec3 calculateOptimalJumpVector(Mob mob, Vec3 target) {
        List<Integer> list = Lists.newArrayList(ALLOWED_ANGLES);
        Collections.shuffle(list);

        for (int i : list) {
            Vec3 vec3 = this.calculateJumpVectorForAngle(mob, target, i);
            if (vec3 != null) {
                return vec3;
            }
        }

        return null;
    }

    @Nullable
    private Vec3 calculateJumpVectorForAngle(Mob mob, Vec3 target, int angle) {
        Vec3 vec3 = mob.position();
        Vec3 vec32 = new Vec3(target.x - vec3.x, 0.0, target.z - vec3.z).normalize().scale(0.5);
        target = target.subtract(vec32);
        Vec3 vec33 = target.subtract(vec3);
        float f = angle * (float) Math.PI / 180.0F;
        double d = Math.atan2(vec33.z, vec33.x);
        double e = vec33.subtract(0.0, vec33.y, 0.0).lengthSqr();
        double g = Math.sqrt(e);
        double h = vec33.y;
        double i = Math.sin(2.0F * f);
        double j = 0.08;
        double k = Math.pow(Math.cos(f), 2.0);
        double l = Math.sin(f);
        double m = Math.cos(f);
        double n = Math.sin(d);
        double o = Math.cos(d);
        double p = e * 0.08 / (g * i - 2.0 * h * k);
        if (p < 0.0) {
            return null;
        }

        double q = Math.sqrt(p);
        if (q > this.maxJumpVelocity) {
            return null;
        }

        double r = q * m;
        double s = q * l;
        int t = Mth.ceil(g / r) * 2;
        double u = 0.0;
        Vec3 vec34 = null;
        EntityDimensions entityDimensions = mob.getDimensions(Pose.LONG_JUMPING);

        for (int v = 0; v < t - 1; v++) {
            u += g / t;
            double w = l / m * u - Math.pow(u, 2.0) * 0.08 / (2.0 * p * Math.pow(m, 2.0));
            double x = u * o;
            double y = u * n;
            Vec3 vec35 = new Vec3(vec3.x + x, vec3.y + w, vec3.z + y);
            if (vec34 != null && !this.isClearTransition(mob, entityDimensions, vec34, vec35)) {
                return null;
            }

            vec34 = vec35;
        }

        return new Vec3(r * o, s, r * n).scale(0.95F);
    }

    private boolean isClearTransition(Mob mob, EntityDimensions dimensions, Vec3 start, Vec3 end) {
        Vec3 vec3 = end.subtract(start);
        double d = Math.min(dimensions.width, dimensions.height);
        int i = Mth.ceil(vec3.length() / d);
        Vec3 vec32 = vec3.normalize();
        Vec3 vec33 = start;

        for (int j = 0; j < i; j++) {
            vec33 = j == i - 1 ? end : vec33.add(vec32.scale(d * 0.9F));
            if (!mob.level().noCollision(mob, dimensions.makeBoundingBox(vec33))) {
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

