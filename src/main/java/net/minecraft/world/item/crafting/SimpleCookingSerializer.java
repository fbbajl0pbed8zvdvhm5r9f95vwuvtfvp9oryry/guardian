package net.minecraft.world.item.crafting;

import com.mojang.datafixers.Products;
import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;

public class SimpleCookingSerializer<T extends AbstractCookingRecipe> implements RecipeSerializer<T> {
    private final CookieBaker<T> factory;
    private final Codec<T> codec;

    public SimpleCookingSerializer(CookieBaker<T> cookieBaker, int i) {
        this.factory = cookieBaker;
        this.codec = RecordCodecBuilder.create((instance) -> {
            Products.P6 var10000 = instance.group(ExtraCodecs.strictOptionalField(Codec.STRING, "group", "").forGetter((abstractCookingRecipe) -> {
                return abstractCookingRecipe.group;
            }), CookingBookCategory.CODEC.fieldOf("category").orElse(CookingBookCategory.MISC).forGetter((abstractCookingRecipe) -> {
                return abstractCookingRecipe.category;
            }), Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter((abstractCookingRecipe) -> {
                return abstractCookingRecipe.ingredient;
            }), BuiltInRegistries.ITEM.byNameCodec().xmap(ItemStack::new, ItemStack::getItem).fieldOf("result").forGetter((abstractCookingRecipe) -> {
                return abstractCookingRecipe.result;
            }), Codec.FLOAT.fieldOf("experience").orElse(0.0F).forGetter((abstractCookingRecipe) -> {
                return abstractCookingRecipe.experience;
            }), Codec.INT.fieldOf("cookingtime").orElse(i).forGetter((abstractCookingRecipe) -> {
                return abstractCookingRecipe.cookingTime;
            }));
            Objects.requireNonNull(cookieBaker);
            return var10000.apply(instance, (Function6)(cookieBaker::create));
        });
    }

    public Codec<T> codec() {
        return this.codec;
    }

    public T fromNetwork(FriendlyByteBuf friendlyByteBuf) {
        String string = friendlyByteBuf.readUtf();
        CookingBookCategory cookingBookCategory = (CookingBookCategory)friendlyByteBuf.readEnum(CookingBookCategory.class);
        Ingredient ingredient = Ingredient.fromNetwork(friendlyByteBuf);
        ItemStack itemStack = friendlyByteBuf.readItem();
        float f = friendlyByteBuf.readFloat();
        int i = friendlyByteBuf.readVarInt();
        return this.factory.create(string, cookingBookCategory, ingredient, itemStack, f, i);
    }

    public void toNetwork(FriendlyByteBuf friendlyByteBuf, T abstractCookingRecipe) {
        friendlyByteBuf.writeUtf(abstractCookingRecipe.group);
        friendlyByteBuf.writeEnum(abstractCookingRecipe.category());
        abstractCookingRecipe.ingredient.toNetwork(friendlyByteBuf);
        friendlyByteBuf.writeItem(abstractCookingRecipe.result);
        friendlyByteBuf.writeFloat(abstractCookingRecipe.experience);
        friendlyByteBuf.writeVarInt(abstractCookingRecipe.cookingTime);
    }

    interface CookieBaker<T extends AbstractCookingRecipe> {
        T create(String var1, CookingBookCategory var2, Ingredient var3, ItemStack var4, float var5, int var6);
    }
}

