package net.minecraft.item;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BedItem extends Item {
    public BedItem() {
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var3.isClient) {
            return true;
        }

        if (var5 != Direction.UP) {
            return false;
        }

        var4 = var4.up();
        BedBlock var9 = (BedBlock)Blocks.BED;
        int var10 = MathHelper.floor(var2.yaw * 4.0F / 360.0F + 0.5) & 3;
        byte var11 = 0;
        byte var12 = 0;
        if (var10 == 0) {
            var12 = 1;
        }

        if (var10 == 1) {
            var11 = -1;
        }

        if (var10 == 2) {
            var12 = -1;
        }

        if (var10 == 3) {
            var11 = 1;
        }

        BlockPos var13 = var4.add(var11, 0, var12);
        if (!var2.canUseItemOn(var4, var5, var1) || !var2.canUseItemOn(var13, var5, var1)) {
            return false;
        }

        if (var3.isAir(var4) && var3.isAir(var13) && World.hasSolidTop(var3, var4.down()) && World.hasSolidTop(var3, var13.down())) {
            var3.setBlockWithMetadata(var4, var9, var10, 3);
            if (var3.getBlock(var4) == var9) {
                var3.setBlockWithMetadata(var13, var9, var10 + 8, 3);
            }

            var1.size--;
            return true;
        } else {
            return false;
        }
    }
}

