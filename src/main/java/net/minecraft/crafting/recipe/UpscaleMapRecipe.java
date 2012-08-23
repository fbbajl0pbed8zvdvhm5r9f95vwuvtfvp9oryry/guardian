package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.map.SavedMapData;

public class UpscaleMapRecipe extends ShapedRecipe {
    public UpscaleMapRecipe() {
        super(
            3,
            3,
            new ItemStack[]{
                new ItemStack(Item.PAPER),
                new ItemStack(Item.PAPER),
                new ItemStack(Item.PAPER),
                new ItemStack(Item.PAPER),
                new ItemStack(Item.FILLED_MAP, 0, -1),
                new ItemStack(Item.PAPER),
                new ItemStack(Item.PAPER),
                new ItemStack(Item.PAPER),
                new ItemStack(Item.PAPER)
            },
            new ItemStack(Item.EMPTY_MAP, 0, 0)
        );
    }

    @Override
    public boolean matches(CraftingInventory var1) {
        if (!super.matches(var1)) {
            return false;
        }

        ItemStack var2 = null;

        for (int var3 = 0; var3 < var1.getSize() && var2 == null; var3++) {
            ItemStack var4 = var1.getItem(var3);
            if (var4 != null && var4.id == Item.FILLED_MAP.id) {
                var2 = var4;
            }
        }

        if (var2 == null) {
            return false;
        }

        SavedMapData var5 = Item.FILLED_MAP.getSavedMapData(var2, MinecraftServer.getInstance().getWorld(0));
        return var5.scale < 4;
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        ItemStack var2 = null;

        for (int var3 = 0; var3 < var1.getSize() && var2 == null; var3++) {
            ItemStack var4 = var1.getItem(var3);
            if (var4 != null && var4.id == Item.FILLED_MAP.id) {
                var2 = var4;
            }
        }

        var2 = var2.copy();
        if (var2.getNbt() == null) {
            var2.setNbt(new NbtCompound());
        }

        var2.getNbt().putBoolean("map_is_scaling", true);
        return var2;
    }
}

