package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_81964429;
import net.minecraft.world.World;

public class StonecutterRecipe extends C_81964429 {
    public StonecutterRecipe(Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack) {
        super(RecipeType.STONECUTTER, RecipeSerializers.STONECUTTER, identifier, string, ingredient, itemStack);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        return this.ingredient.test(inventory.getItem(0));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getRecipeBlock() {
        return new ItemStack(Blocks.STONECUTTER);
    }
}

