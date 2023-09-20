package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;

public class SimpleCraftingRecipeSerializer<T extends CraftingRecipe> implements RecipeSerializer<T> {
    private final SimpleCraftingRecipeSerializer.Factory<T> constructor;
    private final Codec<T> codec;

    public SimpleCraftingRecipeSerializer(SimpleCraftingRecipeSerializer.Factory<T> constructor) {
        this.constructor = constructor;
        this.codec = RecordCodecBuilder.create(
            instance -> instance.group(CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(CraftingRecipe::category))
                .apply(instance, constructor::create)
        );
    }

    @Override
    public Codec<T> codec() {
        return this.codec;
    }

    public T fromNetwork(FriendlyByteBuf buffer) {
        CraftingBookCategory craftingBookCategory = buffer.readEnum(CraftingBookCategory.class);
        return this.constructor.create(craftingBookCategory);
    }

    public void toNetwork(FriendlyByteBuf buffer, T recipe) {
        buffer.writeEnum(recipe.category());
    }

    @FunctionalInterface
    public interface Factory<T extends CraftingRecipe> {
        T create(CraftingBookCategory category);
    }
}

