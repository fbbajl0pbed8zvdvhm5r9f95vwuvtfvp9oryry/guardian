package net.minecraft.crafting.recipe;

import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

public abstract class CustomRecipe implements CraftingRecipe {
    private final Identifier location;

    public CustomRecipe(Identifier identifier) {
        this.location = identifier;
    }

    @Override
    public Identifier getId() {
        return this.location;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getResult() {
        return ItemStack.EMPTY;
    }
}

