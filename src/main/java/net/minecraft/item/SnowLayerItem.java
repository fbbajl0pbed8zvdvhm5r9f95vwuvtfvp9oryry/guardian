package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class SnowLayerItem extends class_1584 {
    public SnowLayerItem(int var1, Block var2) {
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

        int var11 = var3.getBlock(var4, var5, var6);
        if (var11 == Block.SNOW_LAYER.id) {
            Block var12 = Block.BLOCKS[this.method_3464()];
            int var13 = var3.getBlockData(var4, var5, var6);
            int var14 = var13 & 7;
            if (var14 <= 6 && var3.hasEntityIn(var12.getBoundingBox(var3, var4, var5, var6)) && var3.method_4718(var4, var5, var6, var14 + 1 | var13 & -8, 2)) {
                var3.playSound(
                    var4 + 0.5F,
                    var5 + 0.5F,
                    var6 + 0.5F,
                    var12.soundGroup.getPlaceId(),
                    (var12.soundGroup.getVolume() + 1.0F) / 2.0F,
                    var12.soundGroup.getPitch() * 0.8F
                );
                var1.count--;
                return true;
            }
        }

        return super.method_3355(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
    }
}

