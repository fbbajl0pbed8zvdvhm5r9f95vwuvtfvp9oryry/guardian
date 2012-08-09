package net.minecraft.item;

import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.world.World;

public class PaintingItem extends Item {
    public PaintingItem(int var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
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

        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        PaintingEntity var12 = new PaintingEntity(var3, var4, var5, var6, var11);
        if (var12.canSurvive()) {
            if (!var3.isMultiplayer) {
                var3.addEntity(var12);
            }

            var1.size--;
        }

        return true;
    }
}

