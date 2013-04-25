package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class WheatSeedsItem extends Item {
    private int plantBlock;
    private int soilBlock;

    public WheatSeedsItem(int var1, int var2, int var3) {
        super(var1);
        this.plantBlock = var2;
        this.soilBlock = var3;
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 != 1) {
            return false;
        }

        if (var2.canUseItemOn(var4, var5, var6, var7, var1) && var2.canUseItemOn(var4, var5 + 1, var6, var7, var1)) {
            int var11 = var3.getBlock(var4, var5, var6);
            if (var11 == this.soilBlock && var3.isAir(var4, var5 + 1, var6)) {
                var3.setBlock(var4, var5 + 1, var6, this.plantBlock);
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

