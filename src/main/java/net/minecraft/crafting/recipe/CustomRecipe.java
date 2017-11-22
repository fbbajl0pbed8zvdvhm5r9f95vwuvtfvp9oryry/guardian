package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

public interface CustomRecipe extends Recipe {
    @Override
    default boolean isSpecial() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    default ItemStack getResult() {
        return ItemStack.EMPTY;
    }
}

