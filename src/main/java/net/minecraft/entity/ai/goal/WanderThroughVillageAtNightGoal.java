package net.minecraft.entity.ai.goal;

import com.google.common.collect.Lists;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_4402181;
import net.minecraft.unmapped.C_6863048;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class WanderThroughVillageAtNightGoal extends Goal {
    protected final PathFinderMobEntity entity;
    private final double speed;
    private Path path;
    private BlockPos f_7570870;
    private final boolean friendly;
    private final List<BlockPos> f_9546336 = Lists.newArrayList();
    private final int f_5718847;
    private final BooleanSupplier f_5258815;

    public WanderThroughVillageAtNightGoal(PathFinderMobEntity pathFinderMobEntity, double d, boolean bl, int i, BooleanSupplier booleanSupplier) {
        this.entity = pathFinderMobEntity;
        this.speed = d;
        this.friendly = bl;
        this.f_5718847 = i;
        this.f_5258815 = booleanSupplier;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
        if (!(pathFinderMobEntity.getNavigation() instanceof GroundPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob for MoveThroughVillageGoal");
        }
    }

    @Override
    public boolean canStart() {
        this.clampDoorsListSize();
        if (this.friendly && this.entity.world.isSunny()) {
            return false;
        }

        ServerWorld serverWorld = (ServerWorld)this.entity.world;
        BlockPos blockPos = new BlockPos(this.entity);
        if (!serverWorld.m_5492750(blockPos, 6)) {
            return false;
        }

        Vec3d vec3d = TargetFinder.m_6111688(
            this.entity,
            15,
            7,
            blockPos2x -> {
                if (!serverWorld.m_9130187(blockPos2x)) {
                    return Double.NEGATIVE_INFINITY;
                }

                Optional<BlockPos> optionalx = serverWorld.m_4612032()
                    .m_0509194(C_4402181.f_0193851, this::m_0612141, blockPos2x, 10, C_6863048.C_8566788.f_9018643);
                return !optionalx.isPresent() ? Double.NEGATIVE_INFINITY : -optionalx.get().squaredDistanceTo(blockPos);
            }
        );
        if (vec3d == null) {
            return false;
        }

        Optional<BlockPos> optional = serverWorld.m_4612032()
            .m_0509194(C_4402181.f_0193851, this::m_0612141, new BlockPos(vec3d), 10, C_6863048.C_8566788.f_9018643);
        if (!optional.isPresent()) {
            return false;
        }

        this.f_7570870 = optional.get().immutable();
        GroundPathNavigation groundPathNavigation = (GroundPathNavigation)this.entity.getNavigation();
        boolean bl = groundPathNavigation.canPassThroughDoors();
        groundPathNavigation.setCanOpenDoors(this.f_5258815.getAsBoolean());
        this.path = groundPathNavigation.findPath(this.f_7570870, 0);
        groundPathNavigation.setCanOpenDoors(bl);
        if (this.path == null) {
            Vec3d vec3d2 = TargetFinder.getTargetAwayFromPosition(
                this.entity, 10, 7, new Vec3d(this.f_7570870.getX(), this.f_7570870.getY(), this.f_7570870.getZ())
            );
            if (vec3d2 == null) {
                return false;
            }

            groundPathNavigation.setCanOpenDoors(this.f_5258815.getAsBoolean());
            this.path = this.entity.getNavigation().findPath(vec3d2.x, vec3d2.y, vec3d2.z, 0);
            groundPathNavigation.setCanOpenDoors(bl);
            if (this.path == null) {
                return false;
            }
        }

        for (int i = 0; i < this.path.length(); i++) {
            PathNode pathNode = this.path.getNode(i);
            BlockPos blockPos2 = new BlockPos(pathNode.x, pathNode.y + 1, pathNode.z);
            if (AbstractDoorInteractGoal.getDoorBlock(this.entity.world, blockPos2)) {
                this.path = this.entity.getNavigation().findPath(pathNode.x, pathNode.y, pathNode.z, 0);
                break;
            }
        }

        return this.path != null;
    }

    @Override
    public boolean shouldContinue() {
        return this.entity.getNavigation().isDone() ? false : !this.f_7570870.m_6350174(this.entity.m_1784731(), this.entity.m_2698934() + this.f_5718847);
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveAlong(this.path, this.speed);
    }

    @Override
    public void stop() {
        if (this.entity.getNavigation().isDone() || this.f_7570870.m_6350174(this.entity.m_1784731(), this.f_5718847)) {
            this.f_9546336.add(this.f_7570870);
        }
    }

    private boolean m_0612141(BlockPos blockPos) {
        for (BlockPos blockPos2 : this.f_9546336) {
            if (Objects.equals(blockPos, blockPos2)) {
                return false;
            }
        }

        return true;
    }

    private void clampDoorsListSize() {
        if (this.f_9546336.size() > 15) {
            this.f_9546336.remove(0);
        }
    }
}

