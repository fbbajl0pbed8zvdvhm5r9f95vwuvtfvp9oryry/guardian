package net.minecraft.item;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BedItem extends Item {
    public BedItem(int var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var3.isMultiplayer) {
            return true;
        }

        if (var7 != 1) {
            return false;
        }

        var5++;
        BedBlock var11 = (BedBlock)Block.BED;
        int var12 = MathHelper.floor(var2.yaw * 4.0F / 360.0F + 0.5) & 3;
        byte var13 = 0;
        byte var14 = 0;
        if (var12 == 0) {
            var14 = 1;
        }

        if (var12 == 1) {
            var13 = -1;
        }

        if (var12 == 2) {
            var14 = -1;
        }

        if (var12 == 3) {
            var13 = 1;
        }

        if (!var2.canUseItemOn(var4, var5, var6, var7, var1) || !var2.canUseItemOn(var4 + var13, var5, var6 + var14, var7, var1)) {
            return false;
        }

        if (var3.isAir(var4, var5, var6)
            && var3.isAir(var4 + var13, var5, var6 + var14)
            && var3.hasSolidTop(var4, var5 - 1, var6)
            && var3.hasSolidTop(var4 + var13, var5 - 1, var6 + var14)) {
            var3.setBlockWithMetadata(var4, var5, var6, var11.id, var12, 3);
            if (var3.getBlock(var4, var5, var6) == var11.id) {
                var3.setBlockWithMetadata(var4 + var13, var5, var6 + var14, var11.id, var12 + 8, 3);
            }

            var1.size--;
            return true;
        } else {
            return false;
        }
    }
}

