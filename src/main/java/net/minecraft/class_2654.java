package net.minecraft;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

class class_2654 extends WanderAroundGoal {
    private final SilverfishEntity field_12088;
    private Direction field_12089;
    private boolean field_12090;

    public class_2654(SilverfishEntity var1) {
        super(var1, 1.0, 10);
        this.field_12088 = var1;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (this.field_12088.getTarget() != null) {
            return false;
        }

        if (!this.field_12088.getNavigation().isIdle()) {
            return false;
        }

        Random var1 = this.field_12088.getRandom();
        if (var1.nextInt(10) == 0) {
            this.field_12089 = Direction.random(var1);
            BlockPos var2 = new BlockPos(this.field_12088.x, this.field_12088.y + 0.5, this.field_12088.z).offset(this.field_12089);
            BlockState var3 = this.field_12088.world.getBlockState(var2);
            if (InfestedBlock.isInfestable(var3)) {
                this.field_12090 = true;
                return true;
            }
        }

        this.field_12090 = false;
        return super.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return this.field_12090 ? false : super.shouldContinue();
    }

    @Override
    public void start() {
        if (!this.field_12090) {
            super.start();
        } else {
            World var1 = this.field_12088.world;
            BlockPos var2 = new BlockPos(this.field_12088.x, this.field_12088.y + 0.5, this.field_12088.z).offset(this.field_12089);
            BlockState var3 = var1.getBlockState(var2);
            if (InfestedBlock.isInfestable(var3)) {
                var1.setBlockState(var2, Blocks.MONSTER_EGG.getDefaultState().with(InfestedBlock.VARIANT, class_2198.method_8828(var3)), 3);
                this.field_12088.playSpawnEffects();
                this.field_12088.remove();
            }
        }
    }
}

