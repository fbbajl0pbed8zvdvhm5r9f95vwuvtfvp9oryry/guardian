package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class RedstoneItem extends Item {
    public RedstoneItem(int var1) {
        super(var1);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var3.getBlock(var4, var5, var6) != Block.SNOW_LAYER.id) {
            if (var7 == 0) {
                var5--;
            }

            if (var7 == 1) {
                var5++;
            }

            if (var7 == 2) {
                var6--;
            }

            if (var7 == 3) {
                var6++;
            }

            if (var7 == 4) {
                var4--;
            }

            if (var7 == 5) {
                var4++;
            }

            if (!var3.isAir(var4, var5, var6)) {
                return false;
            }
        }

        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (Block.REDSTONE_WIRE.canPlaceBlockAt(var3, var4, var5, var6)) {
            var1.count--;
            var3.method_4719(var4, var5, var6, Block.REDSTONE_WIRE.id);
        }

        return true;
    }
}

