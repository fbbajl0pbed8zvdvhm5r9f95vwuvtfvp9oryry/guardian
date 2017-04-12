package net.minecraft.entity.ai.goal;

import javax.annotation.Nullable;
import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class FlyingWaterAvoidingWanderAroundGoal extends WaterAvoidingWanderAroundGoal {
    public FlyingWaterAvoidingWanderAroundGoal(PathFinderMobEntity pathFinderMobEntity, double d) {
        super(pathFinderMobEntity, d);
    }

    @Nullable
    @Override
    protected Vec3d getTarget() {
        Vec3d vec3d = null;
        if (this.entity.isInWater() || this.entity.checkWaterState()) {
            vec3d = TargetFinder.getTargetOnLand(this.entity, 15, 15);
        }

        if (this.entity.getRandom().nextFloat() >= this.probability) {
            vec3d = this.getTreeTarget();
        }

        return vec3d == null ? super.getTarget() : vec3d;
    }

    @Nullable
    private Vec3d getTreeTarget() {
        BlockPos blockPos = new BlockPos(this.entity);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        BlockPos.Mutable mutable2 = new BlockPos.Mutable();

        for (BlockPos blockPos2 : BlockPos.Mutable.iterateRegionMutable(
            MathHelper.floor(this.entity.x - 3.0),
            MathHelper.floor(this.entity.y - 6.0),
            MathHelper.floor(this.entity.z - 3.0),
            MathHelper.floor(this.entity.x + 3.0),
            MathHelper.floor(this.entity.y + 6.0),
            MathHelper.floor(this.entity.z + 3.0)
        )) {
            if (!blockPos.equals(blockPos2)) {
                Block block = this.entity.world.getBlockState(mutable2.set(blockPos2).move(Direction.DOWN)).getBlock();
                boolean bl = block instanceof AbstractLeavesBlock || block == Blocks.LOG || block == Blocks.LOG2;
                if (bl && this.entity.world.isAir(blockPos2) && this.entity.world.isAir(mutable.set(blockPos2).move(Direction.UP))) {
                    return new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
                }
            }
        }

        return null;
    }
}

