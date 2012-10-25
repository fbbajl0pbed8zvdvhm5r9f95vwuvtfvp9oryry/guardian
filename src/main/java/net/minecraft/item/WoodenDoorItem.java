package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WoodenDoorItem extends Item {
    private Material field_4195;

    public WoodenDoorItem(int var1, Material var2) {
        super(var1);
        this.field_4195 = var2;
        this.maxCount = 1;
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 != 1) {
            return false;
        }

        var5++;
        Block var11;
        if (this.field_4195 == Material.WOOD) {
            var11 = Block.WOODEN_DOOR;
        } else {
            var11 = Block.IRON_DOOR;
        }

        if (!var2.method_4570(var4, var5, var6, var7, var1) || !var2.method_4570(var4, var5 + 1, var6, var7, var1)) {
            return false;
        }

        if (!var11.canPlaceBlockAt(var3, var4, var5, var6)) {
            return false;
        }

        int var12 = MathHelper.floor((var2.yaw + 180.0F) * 4.0F / 360.0F - 0.5) & 3;
        method_3330(var3, var4, var5, var6, var12, var11);
        var1.count--;
        return true;
    }

    public static void method_3330(World var0, int var1, int var2, int var3, int var4, Block var5) {
        byte var6 = 0;
        byte var7 = 0;
        if (var4 == 0) {
            var7 = 1;
        }

        if (var4 == 1) {
            var6 = -1;
        }

        if (var4 == 2) {
            var7 = -1;
        }

        if (var4 == 3) {
            var6 = 1;
        }

        int var8 = (var0.isBlockSolid(var1 - var6, var2, var3 - var7) ? 1 : 0) + (var0.isBlockSolid(var1 - var6, var2 + 1, var3 - var7) ? 1 : 0);
        int var9 = (var0.isBlockSolid(var1 + var6, var2, var3 + var7) ? 1 : 0) + (var0.isBlockSolid(var1 + var6, var2 + 1, var3 + var7) ? 1 : 0);
        boolean var10 = var0.getBlock(var1 - var6, var2, var3 - var7) == var5.id || var0.getBlock(var1 - var6, var2 + 1, var3 - var7) == var5.id;
        boolean var11 = var0.getBlock(var1 + var6, var2, var3 + var7) == var5.id || var0.getBlock(var1 + var6, var2 + 1, var3 + var7) == var5.id;
        boolean var12 = false;
        if (var10 && !var11) {
            var12 = true;
        } else if (var9 > var8) {
            var12 = true;
        }

        var0.field_4555 = true;
        var0.method_3683(var1, var2, var3, var5.id, var4);
        var0.method_3683(var1, var2 + 1, var3, var5.id, 8 | (var12 ? 1 : 0));
        var0.field_4555 = false;
        var0.updateNeighbors(var1, var2, var3, var5.id);
        var0.updateNeighbors(var1, var2 + 1, var3, var5.id);
    }
}

