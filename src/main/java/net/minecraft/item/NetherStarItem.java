package net.minecraft.item;

import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class NetherStarItem extends Item {
    public NetherStarItem(int var1) {
        super(var1);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 == 0) {
            return false;
        }

        if (var7 == 1) {
            return false;
        }

        byte var11 = 0;
        if (var7 == 4) {
            var11 = 1;
        }

        if (var7 == 3) {
            var11 = 2;
        }

        if (var7 == 5) {
            var11 = 3;
        }

        if (!var2.method_3204(var4, var5, var6)) {
            return false;
        }

        PaintingEntity var12 = new PaintingEntity(var3, var4, var5, var6, var11);
        if (var12.isNotObstructed()) {
            if (!var3.isClient) {
                var3.spawnEntity(var12);
            }

            var1.count--;
        }

        return true;
    }
}

