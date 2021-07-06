package net.minecraft.world.item.crafting;

import com.google.gson.JsonObject;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public class SimpleRecipeSerializer<T extends Recipe<?>> implements RecipeSerializer<T> {
    private final Function<ResourceLocation, T> constructor;

    public SimpleRecipeSerializer(Function<ResourceLocation, T> constructor) {
        this.constructor = constructor;
    }

    @Override
    public T fromJson(ResourceLocation recipeId, JsonObject json) {
        return this.constructor.apply(recipeId);
    }

    @Override
    public T fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
        return this.constructor.apply(recipeId);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, T recipe) {
    }
}

