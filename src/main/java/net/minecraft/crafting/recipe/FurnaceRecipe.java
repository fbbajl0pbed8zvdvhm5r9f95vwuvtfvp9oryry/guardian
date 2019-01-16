package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

public class FurnaceRecipe extends SmeltingRecipe {
    public FurnaceRecipe(Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack, float f, int i) {
        super(RecipeType.SMELTING, identifier, string, ingredient, itemStack, f, i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getRecipeBlock() {
        return new ItemStack(Blocks.FURNACE);
    }

    @Override
    public RecipeSerializers<?> getSerializer() {
        return RecipeSerializers.SMELTING;
    }
}

