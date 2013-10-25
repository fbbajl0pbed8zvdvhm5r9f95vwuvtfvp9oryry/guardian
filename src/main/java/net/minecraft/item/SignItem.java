package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SignItem extends Item {
    public SignItem() {
        this.maxCount = 16;
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 == 0) {
            return false;
        }

        if (!var3.getBlock(var4, var5, var6).getMaterial().isSolid()) {
            return false;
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

        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (!Blocks.STANDING_SIGN.canPlaceBlockAt(var3, var4, var5, var6)) {
            return false;
        }

        if (var3.isClient) {
            return true;
        }

        if (var7 == 1) {
            int var11 = MathHelper.floor((var2.yaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
            var3.setBlock(var4, var5, var6, Blocks.STANDING_SIGN, var11, 3);
        } else {
            var3.setBlock(var4, var5, var6, Blocks.WALL_SIGN, var7, 3);
        }

        var1.count--;
        SignBlockEntity var12 = (SignBlockEntity)var3.getBlockEntity(var4, var5, var6);
        if (var12 != null) {
            var2.method_4572(var12);
        }

        return true;
    }
}

