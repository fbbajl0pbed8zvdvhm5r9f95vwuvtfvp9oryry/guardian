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
            return this.enderman.getCarriedBlock().getMaterial() == Material.AIR ? false : this.enderman.getRandom().nextInt(2000) == 0;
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
        if (var7.getMaterial() == Material.AIR && var8.getMaterial() != Material.AIR && var8.isCube()) {
            var2.setBlockWithMetadata(var6, this.enderman.getCarriedBlock(), this.enderman.getCarriedBlockMetadata(), 3);
            this.enderman.setCarriedBlock(Blocks.AIR);
        }
    }
}

