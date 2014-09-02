package net.minecraft;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

class class_2642 extends Goal {
    private EndermanEntity field_12061;

    public class_2642(EndermanEntity var1) {
        this.field_12061 = var1;
    }

    @Override
    public boolean canStart() {
        if (!this.field_12061.world.getGameRules().getBoolean("mobGriefing")) {
            return false;
        } else {
            return this.field_12061.getCarriedBlock().getBlock().getMaterial() != Material.AIR ? false : this.field_12061.getRandom().nextInt(20) == 0;
        }
    }

    @Override
    public void tick() {
        Random var1 = this.field_12061.getRandom();
        World var2 = this.field_12061.world;
        int var3 = MathHelper.floor(this.field_12061.x - 2.0 + var1.nextDouble() * 4.0);
        int var4 = MathHelper.floor(this.field_12061.y + var1.nextDouble() * 3.0);
        int var5 = MathHelper.floor(this.field_12061.z - 2.0 + var1.nextDouble() * 4.0);
        BlockPos var6 = new BlockPos(var3, var4, var5);
        BlockState var7 = var2.getBlockState(var6);
        Block var8 = var7.getBlock();
        if (EndermanEntity.method_11181().contains(var8)) {
            this.field_12061.setCarriedBlock(var7);
            var2.setBlockState(var6, Blocks.AIR.getDefaultState());
        }
    }
}

