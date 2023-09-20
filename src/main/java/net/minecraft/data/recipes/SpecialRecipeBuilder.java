package net.minecraft.data.recipes;

import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class SpecialRecipeBuilder extends CraftingRecipeBuilder {
    final RecipeSerializer<?> serializer;

    public SpecialRecipeBuilder(RecipeSerializer<?> serializer) {
        this.serializer = serializer;
    }

    public static SpecialRecipeBuilder special(RecipeSerializer<? extends CraftingRecipe> serializer) {
        return new SpecialRecipeBuilder(serializer);
    }

    public void save(RecipeOutput recipeOutput, String recipeId) {
        this.save(recipeOutput, new ResourceLocation(recipeId));
    }

    public void save(RecipeOutput recipeOutput, final ResourceLocation recipeId) {
        recipeOutput.accept(new CraftingRecipeBuilder.CraftingResult(CraftingBookCategory.MISC) {
            @Override
            public RecipeSerializer<?> type() {
                return SpecialRecipeBuilder.this.serializer;
            }

            @Override
            public ResourceLocation id() {
                return recipeId;
            }

            @Nullable
            @Override
            public AdvancementHolder advancement() {
                return null;
            }
        });
    }
}

