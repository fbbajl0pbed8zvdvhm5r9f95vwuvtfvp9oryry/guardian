package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

public abstract class CustomRecipe implements Recipe {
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

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getResult() {
        return ItemStack.EMPTY;
    }
}

