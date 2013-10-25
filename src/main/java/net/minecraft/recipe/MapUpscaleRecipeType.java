package net.minecraft.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class MapUpscaleRecipeType extends ShapedRecipeType {
    public MapUpscaleRecipeType() {
        super(
            3,
            3,
            new ItemStack[]{
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.FILLED_MAP, 0, 32767),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER)
            },
            new ItemStack(Items.MAP, 0, 0)
        );
    }

    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        if (!super.matches(var1, var2)) {
            return false;
        }

        ItemStack var3 = null;

        for (int var4 = 0; var4 < var1.getInvSize() && var3 == null; var4++) {
            ItemStack var5 = var1.getInvStack(var4);
            if (var5 != null && var5.getItem() == Items.FILLED_MAP) {
                var3 = var5;
            }
        }

        if (var3 == null) {
            return false;
        }

        MapState var6 = Items.FILLED_MAP.getMapState(var3, var2);
        return var6 == null ? false : var6.scale < 4;
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        ItemStack var2 = null;

        for (int var3 = 0; var3 < var1.getInvSize() && var2 == null; var3++) {
            ItemStack var4 = var1.getInvStack(var3);
            if (var4 != null && var4.getItem() == Items.FILLED_MAP) {
                var2 = var4;
            }
        }

        var2 = var2.copy();
        var2.count = 1;
        if (var2.getNbt() == null) {
            var2.setNbt(new NbtCompound());
        }

        var2.getNbt().putBoolean("map_is_scaling", true);
        return var2;
    }
}

