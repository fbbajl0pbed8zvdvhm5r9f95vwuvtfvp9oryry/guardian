package net.minecraft.crafting.recipe;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public abstract class Recipe {
    protected Identifier location;

    public Recipe(Identifier identifier) {
        this.location = identifier;
    }

    public Identifier getLocation() {
        return this.location;
    }

    public abstract boolean matches(CraftingInventory craftingInventory, World world);

    public abstract ItemStack getResult(CraftingInventory craftingInventory);

    public abstract int size();

    public abstract ItemStack getResult();

    public abstract DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory);

    @Environment(EnvType.CLIENT)
    public abstract List<ItemStack> getIngredients();

    public boolean isSpecial() {
        return false;
    }
}

