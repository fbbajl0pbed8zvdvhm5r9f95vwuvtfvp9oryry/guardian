package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public abstract class Recipe implements Comparable<Recipe> {
    protected String group;

    public Recipe() {
        this("");
    }

    public Recipe(String string) {
        this.group = string;
    }

    @Environment(EnvType.CLIENT)
    public String getGroup() {
        return this.group;
    }

    public abstract boolean matches(CraftingInventory craftingInventory, World world);

    public abstract ItemStack getResult(CraftingInventory craftingInventory);

    @Environment(EnvType.CLIENT)
    public abstract int size();

    public abstract ItemStack getResult();

    public abstract DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory);

    @Environment(EnvType.CLIENT)
    public DefaultedList<Ingredient> getIngredients() {
        return DefaultedList.ofNull();
    }

    public boolean isSpecial() {
        return false;
    }

    public int compareTo(Recipe recipe) {
        return CraftingManager.REGISTRY.getKey(this).toString().compareTo(CraftingManager.REGISTRY.getKey(recipe).toString());
    }
}

