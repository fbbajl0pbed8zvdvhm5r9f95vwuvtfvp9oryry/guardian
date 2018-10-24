package net.minecraft.world;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;

public class PathNavigationListener implements WorldEventListener {
    private final List<PathNavigation> navigations = Lists.newArrayList();

    @Override
    public void notifyBlockChanged(BlockView blockView, BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        if (this.blockShapeChanged(blockView, blockPos, blockState, blockState2)) {
            int j = 0;

            for (int k = this.navigations.size(); j < k; j++) {
                PathNavigation pathNavigation = this.navigations.get(j);
                if (pathNavigation != null && !pathNavigation.hasDelayedRecomputation()) {
                    Path path = pathNavigation.getPath();
                    if (path != null && !path.isDone() && path.length() != 0) {
                        PathNode pathNode = pathNavigation.path.getTarget();
                        double d = blockPos.squaredDistanceTo(
                            (pathNode.x + pathNavigation.mob.x) / 2.0, (pathNode.y + pathNavigation.mob.y) / 2.0, (pathNode.z + pathNavigation.mob.z) / 2.0
                        );
                        int l = (path.length() - path.getCurrentIndex()) * (path.length() - path.getCurrentIndex());
                        if (d < l) {
                            pathNavigation.recomputePath();
                        }
                    }
                }
            }
        }
    }

    protected boolean blockShapeChanged(BlockView blockView, BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        VoxelShape voxelShape = blockState.getCollisionShape(blockView, blockPos);
        VoxelShape voxelShape2 = blockState2.getCollisionShape(blockView, blockPos);
        return VoxelShapes.overlap(voxelShape, voxelShape2, BooleanOp.NOT_EQUALS);
    }

    @Override
    public void notifyRegionChanged(int i, int j, int k, int l, int m, int n) {
    }

    @Override
    public void playSound(
        @Nullable PlayerEntity playerEntity, SoundEvent soundEvent, SoundCategory soundCategory, double d, double e, double f, float g, float h
    ) {
    }

    @Override
    public void playSound(@Nullable PlayerEntity playerEntity, SoundEvent soundEvent, SoundCategory soundCategory, Entity entity, float f, float g) {
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double i) {
    }

    @Override
    public void notifyEntityAdded(Entity entity) {
        if (entity instanceof MobEntity) {
            this.navigations.add(((MobEntity)entity).getNavigation());
        }
    }

    @Override
    public void notifyEntityRemoved(Entity entity) {
        if (entity instanceof MobEntity) {
            this.navigations.remove(((MobEntity)entity).getNavigation());
        }
    }

    @Override
    public void playGlobalSound(SoundEvent soundEvent, BlockPos blockPos) {
    }

    @Override
    public void doGlobalEvent(int i, BlockPos blockPos, int j) {
    }

    @Override
    public void doEvent(PlayerEntity playerEntity, int i, BlockPos blockPos, int j) {
    }

    @Override
    public void updateBlockMiningProgress(int i, BlockPos blockPos, int j) {
    }
}

