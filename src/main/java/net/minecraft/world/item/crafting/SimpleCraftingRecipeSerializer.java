package net.minecraft.world.item.crafting;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;

public class SimpleCraftingRecipeSerializer<T extends CraftingRecipe> implements RecipeSerializer<T> {
    private final Factory<T> constructor;
    private final Codec<T> codec;

    public SimpleCraftingRecipeSerializer(Factory<T> factory) {
        this.constructor = factory;
        this.codec = RecordCodecBuilder.create((instance) -> {
            Products.P1 var10000 = instance.group(CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(CraftingRecipe::category));
            Objects.requireNonNull(factory);
            return var10000.apply(instance, (Function)(factory::create));
        });
    }

    public Codec<T> codec() {
        return this.codec;
    }

    public T fromNetwork(FriendlyByteBuf friendlyByteBuf) {
        CraftingBookCategory craftingBookCategory = (CraftingBookCategory)friendlyByteBuf.readEnum(CraftingBookCategory.class);
        return this.constructor.create(craftingBookCategory);
    }

    public void toNetwork(FriendlyByteBuf friendlyByteBuf, T craftingRecipe) {
        friendlyByteBuf.writeEnum(craftingRecipe.category());
    }

    @FunctionalInterface
    public interface Factory<T extends CraftingRecipe> {
        T create(CraftingBookCategory var1);
    }
}

