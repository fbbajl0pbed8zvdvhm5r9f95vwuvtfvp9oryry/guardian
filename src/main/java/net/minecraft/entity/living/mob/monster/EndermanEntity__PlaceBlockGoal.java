package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

class EndermanEntity__PlaceBlockGoal extends Goal {
    private EndermanEntity enderman;

    public EndermanEntity__PlaceBlockGoal(EndermanEntity var1) {
        this.enderman = var1;
    }

    @Override
    public boolean canStart() {
        if (!this.enderman.world.getGameRules().getBoolean("mobGriefing")) {
            return false;
        } else {
            return this.enderman.getCarriedBlock().getBlock().getMaterial() == Material.AIR ? false : this.enderman.getRandom().nextInt(2000) == 0;
        }
    }

    @Override
    public void tick() {
        Random var1 = this.enderman.getRandom();
        World var2 = this.enderman.world;
        int var3 = MathHelper.floor(this.enderman.x - 1.0 + var1.nextDouble() * 2.0);
        int var4 = MathHelper.floor(this.enderman.y + var1.nextDouble() * 2.0);
        int var5 = MathHelper.floor(this.enderman.z - 1.0 + var1.nextDouble() * 2.0);
        BlockPos var6 = new BlockPos(var3, var4, var5);
        Block var7 = var2.getBlockState(var6).getBlock();
        Block var8 = var2.getBlockState(var6.down()).getBlock();
        if (this.canPlaceBlock(var2, var6, this.enderman.getCarriedBlock().getBlock(), var7, var8)) {
            var2.setBlockState(var6, this.enderman.getCarriedBlock(), 3);
            this.enderman.setCarriedBlock(Blocks.AIR.defaultState());
        }
    }

    private boolean canPlaceBlock(World var1, BlockPos var2, Block var3, Block var4, Block var5) {
        if (!var3.canBePlaced(var1, var2)) {
            return false;
        } else if (var4.getMaterial() != Material.AIR) {
            return false;
        } else {
            return var5.getMaterial() == Material.AIR ? false : var5.isCube();
        }
    }
}

