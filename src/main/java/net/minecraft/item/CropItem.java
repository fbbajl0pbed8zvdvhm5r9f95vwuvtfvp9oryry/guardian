package net.minecraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class CropItem extends FoodItem {
    private int field_5450;
    private int field_5451;

    public CropItem(int var1, int var2, float var3, int var4, int var5) {
        super(var1, var2, var3, false);
        this.field_5450 = var4;
        this.field_5451 = var5;
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 != 1) {
            return false;
        }

        if (var2.method_4570(var4, var5, var6, var7, var1) && var2.method_4570(var4, var5 + 1, var6, var7, var1)) {
            int var11 = var3.getBlock(var4, var5, var6);
            if (var11 == this.field_5451 && var3.isAir(var4, var5 + 1, var6)) {
                var3.method_4719(var4, var5 + 1, var6, this.field_5450);
                var1.count--;
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}

