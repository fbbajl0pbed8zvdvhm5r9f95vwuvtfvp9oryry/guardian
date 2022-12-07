package net.minecraft.world.item.crafting;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public class SimpleCraftingRecipeSerializer<T extends CraftingRecipe> implements RecipeSerializer<T> {
    private final SimpleCraftingRecipeSerializer.Factory<T> constructor;

    public SimpleCraftingRecipeSerializer(SimpleCraftingRecipeSerializer.Factory<T> constructor) {
        this.constructor = constructor;
    }

    public T fromJson(ResourceLocation recipeId, JsonObject serializedRecipe) {
        CraftingBookCategory craftingBookCategory = CraftingBookCategory.CODEC
            .byName(GsonHelper.getAsString(serializedRecipe, "category", null), CraftingBookCategory.MISC);
        return this.constructor.create(recipeId, craftingBookCategory);
    }

    public T fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
        CraftingBookCategory craftingBookCategory = buffer.readEnum(CraftingBookCategory.class);
        return this.constructor.create(recipeId, craftingBookCategory);
    }

    public void toNetwork(FriendlyByteBuf buffer, T recipe) {
        buffer.writeEnum(recipe.category());
    }

    @FunctionalInterface
    public interface Factory<T extends CraftingRecipe> {
        T create(ResourceLocation id, CraftingBookCategory category);
    }
}

