package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public interface Recipe {
    boolean matches(CraftingInventory craftingInventory, World world);

    ItemStack getResult(CraftingInventory craftingInventory);

    @Environment(EnvType.CLIENT)
    boolean fits(int i, int j);

    @Environment(EnvType.CLIENT)
    ItemStack getResult();

    default DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory) {
        DefaultedList<ItemStack> defaultedList = DefaultedList.of(craftingInventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            Item item = craftingInventory.getItem(i).getItem();
            if (item.hasRecipeRemainder()) {
                defaultedList.set(i, new ItemStack(item.getRecipeRemainder()));
            }
        }

        return defaultedList;
    }

    default DefaultedList<Ingredient> getIngredients() {
        return DefaultedList.ofNull();
    }

    default boolean isSpecial() {
        return false;
    }

    Identifier getId();

    @Environment(EnvType.CLIENT)
    default String getGroup() {
        return "";
    }

    RecipeSerializer<?> getSerializer();
}

