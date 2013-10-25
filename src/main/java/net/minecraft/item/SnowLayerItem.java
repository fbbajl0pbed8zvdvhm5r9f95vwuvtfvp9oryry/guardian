package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class SnowLayerItem extends class_1584 {
    public SnowLayerItem(Block var1, Block var2) {
        super(var1, var2);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var1.count == 0) {
            return false;
        }

        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        Block var11 = var3.getBlock(var4, var5, var6);
        if (var11 == Blocks.SNOW_LAYER) {
            int var12 = var3.getBlockData(var4, var5, var6);
            int var13 = var12 & 7;
            if (var13 <= 6
                && var3.hasEntityIn(this.block.getBoundingBox(var3, var4, var5, var6))
                && var3.method_4718(var4, var5, var6, var13 + 1 | var12 & -8, 2)) {
                var3.playSound(
                    var4 + 0.5F,
                    var5 + 0.5F,
                    var6 + 0.5F,
                    this.block.soundGroup.getPlaceId(),
                    (this.block.soundGroup.getVolume() + 1.0F) / 2.0F,
                    this.block.soundGroup.getPitch() * 0.8F
                );
                var1.count--;
                return true;
            }
        }

        return super.method_3355(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
    }
}

