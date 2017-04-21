package net.minecraft.crafting.recipe;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public abstract class Recipe implements Comparable<Recipe> {
    protected Identifier location;
    protected String group;

    public Recipe(Identifier identifier) {
        this.location = identifier;
        this.group = "";
    }

    public Recipe(Identifier identifier, String string) {
        this.location = identifier;
        this.group = string;
    }

    public Identifier getLocation() {
        return this.location;
    }

    @Environment(EnvType.CLIENT)
    public String getGroup() {
        return this.group;
    }

    public abstract boolean matches(CraftingInventory craftingInventory, World world);

    public abstract ItemStack getResult(CraftingInventory craftingInventory);

    public abstract int size();

    public abstract ItemStack getResult();

    public abstract DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory);

    public boolean isSpecial() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public abstract List<ItemStack> getIngredients();

    public int compareTo(Recipe recipe) {
        return this.getLocation().compareTo(recipe.getLocation());
    }
}

