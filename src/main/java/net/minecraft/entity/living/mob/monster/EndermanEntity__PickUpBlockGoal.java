package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

class EndermanEntity__PickUpBlockGoal extends Goal {
    private EndermanEntity enderman;

    public EndermanEntity__PickUpBlockGoal(EndermanEntity var1) {
        this.enderman = var1;
    }

    @Override
    public boolean canStart() {
        if (!this.enderman.world.getGameRules().getBoolean("mobGriefing")) {
            return false;
        } else {
            return this.enderman.getCarriedBlock().getBlock().getMaterial() != Material.AIR ? false : this.enderman.getRandom().nextInt(20) == 0;
        }
    }

    @Override
    public void tick() {
        Random var1 = this.enderman.getRandom();
        World var2 = this.enderman.world;
        int var3 = MathHelper.floor(this.enderman.x - 2.0 + var1.nextDouble() * 4.0);
        int var4 = MathHelper.floor(this.enderman.y + var1.nextDouble() * 3.0);
        int var5 = MathHelper.floor(this.enderman.z - 2.0 + var1.nextDouble() * 4.0);
        BlockPos var6 = new BlockPos(var3, var4, var5);
        BlockState var7 = var2.getBlockState(var6);
        Block var8 = var7.getBlock();
        if (EndermanEntity.m_88080007().contains(var8)) {
            this.enderman.setCarriedBlock(var7);
            var2.setBlockState(var6, Blocks.AIR.defaultState());
        }
    }
}

