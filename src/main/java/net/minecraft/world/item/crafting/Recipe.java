package net.minecraft.world.item.crafting;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public interface Recipe<C extends Container> {
    boolean matches(C var1, Level var2);

    ItemStack assemble(C var1);

    @Environment(EnvType.CLIENT)
    boolean canCraftInDimensions(int var1, int var2);

    ItemStack getResultItem();

    default NonNullList<ItemStack> getRemainingItems(C container) {
        NonNullList<ItemStack> nonNullList = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);

        for(int i = 0; i < nonNullList.size(); ++i) {
            Item item = container.getItem(i).getItem();
            if (item.hasCraftingRemainingItem()) {
                nonNullList.set(i, new ItemStack(item.getCraftingRemainingItem()));
            }
        }

        return nonNullList;
    }

    default NonNullList<Ingredient> getIngredients() {
        return NonNullList.create();
    }

    default boolean isSpecial() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    default String getGroup() {
        return "";
    }

    @Environment(EnvType.CLIENT)
    default ItemStack getToastSymbol() {
        return new ItemStack(Blocks.CRAFTING_TABLE);
    }

    ResourceLocation getId();

    RecipeSerializer<?> getSerializer();

    RecipeType<?> getType();

    @Environment(EnvType.CLIENT)
    default boolean isIncomplete() {
        NonNullList<Ingredient> nonNullList = this.getIngredients();
        return nonNullList.isEmpty() || nonNullList.stream().anyMatch((ingredient) -> {
            return ingredient.getItems().length == 0;
        });
    }
}

