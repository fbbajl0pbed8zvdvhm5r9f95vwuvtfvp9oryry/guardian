package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

class SilverfishEntity__InfestStoneGoal extends WanderAroundGoal {
    private SilverfishEntity silverfish;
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
            World var2 = this.silverfish.world;
            this.dir = Direction.pick(var1);
            BlockPos var3 = new BlockPos(this.silverfish.x, this.silverfish.y + 0.5, this.silverfish.z).offset(this.dir);
            Block var4 = var2.getBlockState(var3).getBlock();
            int var5 = var2.getBlockMetadata(var3);
            if (InfestedBlock.canBeInfested(var4, var5)) {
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
        if (this.infest) {
            World var1 = this.silverfish.world;
            Random var2 = this.silverfish.getRandom();
            BlockPos var3 = new BlockPos(this.silverfish.x, this.silverfish.y + 0.5, this.silverfish.z).offset(this.dir);
            Block var4 = var1.getBlockState(var3).getBlock();
            int var5 = var1.getBlockMetadata(var3);
            if (InfestedBlock.canBeInfested(var4, var5)) {
                var1.setBlockWithMetadata(var3, Blocks.MONSTER_EGG, InfestedBlock.getVariant(var4, var5), 3);
                this.silverfish.animateSpawn();
                this.silverfish.remove();
            }
        } else {
            super.start();
        }
    }
}

