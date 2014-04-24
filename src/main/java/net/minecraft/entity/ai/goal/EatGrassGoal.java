package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.TallPlantBlock__Type;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EatGrassGoal extends Goal {
    private MobEntity mob;
    private World world;
    int timer;

    public EatGrassGoal(MobEntity var1) {
        this.mob = var1;
        this.world = var1.world;
        this.setControls(7);
    }

    @Override
    public boolean canStart() {
        if (this.mob.getRandom().nextInt(this.mob.isBaby() ? 50 : 1000) != 0) {
            return false;
        }

        int var1 = MathHelper.floor(this.mob.x);
        int var2 = MathHelper.floor(this.mob.y);
        int var3 = MathHelper.floor(this.mob.z);
        return this.world.getBlock(new BlockPos(var1, var2, var3)) == Blocks.TALLGRASS
                && this.world.getBlockMetadata(new BlockPos(var1, var2, var3)) == TallPlantBlock__Type.GRASS.getId()
            ? true
            : this.world.getBlock(new BlockPos(var1, var2 - 1, var3)) == Blocks.GRASS;
    }

    @Override
    public void start() {
        this.timer = 40;
        this.world.doEntityEvent(this.mob, (byte)10);
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.timer = 0;
    }

    @Override
    public boolean shouldContinue() {
        return this.timer > 0;
    }

    public int getTimer() {
        return this.timer;
    }

    @Override
    public void tick() {
        this.timer = Math.max(0, this.timer - 1);
        if (this.timer == 4) {
            int var1 = MathHelper.floor(this.mob.x);
            int var2 = MathHelper.floor(this.mob.y);
            int var3 = MathHelper.floor(this.mob.z);
            if (this.world.getBlock(new BlockPos(var1, var2, var3)) == Blocks.TALLGRASS) {
                if (this.world.getGameRules().getBoolean("mobGriefing")) {
                    this.world.breakBlock(new BlockPos(var1, var2, var3), false);
                }

                this.mob.onEatingGrass();
            } else if (this.world.getBlock(new BlockPos(var1, var2 - 1, var3)) == Blocks.GRASS) {
                if (this.world.getGameRules().getBoolean("mobGriefing")) {
                    this.world.doEvent(2001, new BlockPos(var1, var2 - 1, var3), Block.getId(Blocks.GRASS));
                    this.world.setBlockWithMetadata(new BlockPos(var1, var2 - 1, var3), Blocks.DIRT, 0, 2);
                }

                this.mob.onEatingGrass();
            }
        }
    }
}

