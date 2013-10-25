package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class CropItem extends FoodItem {
    private Block crop;
    private Block soil;

    public CropItem(int var1, float var2, Block var3, Block var4) {
        super(var1, var2, false);
        this.crop = var3;
        this.soil = var4;
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 != 1) {
            return false;
        } else if (!var2.method_4570(var4, var5, var6, var7, var1) || !var2.method_4570(var4, var5 + 1, var6, var7, var1)) {
            return false;
        } else if (var3.getBlock(var4, var5, var6) == this.soil && var3.isAir(var4, var5 + 1, var6)) {
            var3.method_4719(var4, var5 + 1, var6, this.crop);
            var1.count--;
            return true;
        } else {
            return false;
        }
    }
}

