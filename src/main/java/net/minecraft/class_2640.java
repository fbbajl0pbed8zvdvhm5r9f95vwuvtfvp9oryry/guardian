package net.minecraft;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

class class_2640 extends Goal {
    private EndermanEntity field_12056;

    public class_2640(EndermanEntity var1) {
        this.field_12056 = var1;
    }

    @Override
    public boolean canStart() {
        if (!this.field_12056.world.getGameRules().getBoolean("mobGriefing")) {
            return false;
        } else {
            return this.field_12056.getCarriedBlock().getBlock().getMaterial() == Material.AIR ? false : this.field_12056.getRandom().nextInt(2000) == 0;
        }
    }

    @Override
    public void tick() {
        Random var1 = this.field_12056.getRandom();
        World var2 = this.field_12056.world;
        int var3 = MathHelper.floor(this.field_12056.x - 1.0 + var1.nextDouble() * 2.0);
        int var4 = MathHelper.floor(this.field_12056.y + var1.nextDouble() * 2.0);
        int var5 = MathHelper.floor(this.field_12056.z - 1.0 + var1.nextDouble() * 2.0);
        BlockPos var6 = new BlockPos(var3, var4, var5);
        Block var7 = var2.getBlockState(var6).getBlock();
        Block var8 = var2.getBlockState(var6.down()).getBlock();
        if (this.method_11183(var2, var6, this.field_12056.getCarriedBlock().getBlock(), var7, var8)) {
            var2.setBlockState(var6, this.field_12056.getCarriedBlock(), 3);
            this.field_12056.setCarriedBlock(Blocks.AIR.getDefaultState());
        }
    }

    private boolean method_11183(World var1, BlockPos var2, Block var3, Block var4, Block var5) {
        if (!var3.canBePlacedAtPos(var1, var2)) {
            return false;
        } else if (var4.getMaterial() != Material.AIR) {
            return false;
        } else {
            return var5.getMaterial() == Material.AIR ? false : var5.renderAsNormalBlock();
        }
    }
}

