package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.block.InfestedBlock__Variant;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

class SilverfishEntity__InfestStoneGoal extends WanderAroundGoal {
    private final SilverfishEntity silverfish;
    private Direction dir;
    private boolean infest;

    public SilverfishEntity__InfestStoneGoal(SilverfishEntity var1) {
        super(var1, 1.0, 10);
        this.silverfish = var1;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (this.silverfish.getAttackTarget() != null) {
            return false;
        }

        if (!this.silverfish.getNavigation().isDone()) {
            return false;
        }

        Random var1 = this.silverfish.getRandom();
        if (var1.nextInt(10) == 0) {
            this.dir = Direction.pick(var1);
            BlockPos var2 = new BlockPos(this.silverfish.x, this.silverfish.y + 0.5, this.silverfish.z).offset(this.dir);
            BlockState var3 = this.silverfish.world.getBlockState(var2);
            if (InfestedBlock.canBeInfested(var3)) {
                this.infest = true;
                return true;
            }
        }

        this.infest = false;
        return super.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return this.infest ? false : super.shouldContinue();
    }

    @Override
    public void start() {
        if (!this.infest) {
            super.start();
        } else {
            World var1 = this.silverfish.world;
            BlockPos var2 = new BlockPos(this.silverfish.x, this.silverfish.y + 0.5, this.silverfish.z).offset(this.dir);
            BlockState var3 = var1.getBlockState(var2);
            if (InfestedBlock.canBeInfested(var3)) {
                var1.setBlockState(var2, Blocks.MONSTER_EGG.defaultState().set(InfestedBlock.VARIANT, InfestedBlock__Variant.byHostState(var3)), 3);
                this.silverfish.animateSpawn();
                this.silverfish.remove();
            }
        }
    }
}

