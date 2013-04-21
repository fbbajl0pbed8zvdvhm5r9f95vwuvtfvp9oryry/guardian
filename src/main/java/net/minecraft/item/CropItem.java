package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class CropItem extends FoodItem {
    private int plant;
    private int soil;

    public CropItem(int var1, int var2, float var3, int var4, int var5) {
        super(var1, var2, var3, false);
        this.plant = var4;
        this.soil = var5;
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 != 1) {
            return false;
        }

        if (var2.canUseItemOn(var4, var5, var6, var7, var1) && var2.canUseItemOn(var4, var5 + 1, var6, var7, var1)) {
            int var11 = var3.getBlock(var4, var5, var6);
            if (var11 == this.soil && var3.isAir(var4, var5 + 1, var6)) {
                var3.setBlock(var4, var5 + 1, var6, this.plant);
                var1.size--;
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}

