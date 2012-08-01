package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EatGrassGoal extends Goal {
    private MobEntity mob;
    private World world;
    int timer = 0;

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
        return this.world.getBlock(var1, var2, var3) == Block.TALLGRASS.id && this.world.getBlockMetadata(var1, var2, var3) == 1
            ? true
            : this.world.getBlock(var1, var2 - 1, var3) == Block.GRASS.id;
    }

    @Override
    public void start() {
        this.timer = 40;
        this.world.doEntityEvent(this.mob, (byte)10);
        this.mob.getPathNavigation().stop();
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
            if (this.world.getBlock(var1, var2, var3) == Block.TALLGRASS.id) {
                this.world.doEvent(2001, var1, var2, var3, Block.TALLGRASS.id + 4096);
                this.world.setBlock(var1, var2, var3, 0);
                this.mob.eatGrass();
            } else if (this.world.getBlock(var1, var2 - 1, var3) == Block.GRASS.id) {
                this.world.doEvent(2001, var1, var2 - 1, var3, Block.GRASS.id);
                this.world.setBlock(var1, var2 - 1, var3, Block.DIRT.id);
                this.mob.eatGrass();
            }
        }
    }
}

