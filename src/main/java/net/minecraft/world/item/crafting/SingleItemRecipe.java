package net.minecraft.world.item.crafting;

import com.mojang.datafixers.Products;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public abstract class SingleItemRecipe implements Recipe<Container> {
    protected final Ingredient ingredient;
    protected final ItemStack result;
    private final RecipeType<?> type;
    private final RecipeSerializer<?> serializer;
    protected final String group;

    public SingleItemRecipe(RecipeType<?> recipeType, RecipeSerializer<?> recipeSerializer, String string, Ingredient ingredient, ItemStack itemStack) {
        this.type = recipeType;
        this.serializer = recipeSerializer;
        this.group = string;
        this.ingredient = ingredient;
        this.result = itemStack;
    }

    public RecipeType<?> getType() {
        return this.type;
    }

    public RecipeSerializer<?> getSerializer() {
        return this.serializer;
    }

    public String getGroup() {
        return this.group;
    }

    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return this.result;
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> nonNullList = NonNullList.create();
        nonNullList.add(this.ingredient);
        return nonNullList;
    }

    public boolean canCraftInDimensions(int i, int j) {
        return true;
    }

    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return this.result.copy();
    }

    public static class Serializer<T extends SingleItemRecipe> implements RecipeSerializer<T> {
        final SingleItemMaker<T> factory;
        private final Codec<T> codec;

        protected Serializer(SingleItemMaker<T> singleItemMaker) {
            this.factory = singleItemMaker;
            this.codec = RecordCodecBuilder.create((instance) -> {
                Products.P4 var10000 = instance.group(ExtraCodecs.strictOptionalField(Codec.STRING, "group", "").forGetter((singleItemRecipe) -> {
                    return singleItemRecipe.group;
                }), Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter((singleItemRecipe) -> {
                    return singleItemRecipe.ingredient;
                }), BuiltInRegistries.ITEM.byNameCodec().fieldOf("result").forGetter((singleItemRecipe) -> {
                    return singleItemRecipe.result.getItem();
                }), Codec.INT.fieldOf("count").forGetter((singleItemRecipe) -> {
                    return singleItemRecipe.result.getCount();
                }));
                Objects.requireNonNull(singleItemMaker);
                return var10000.apply(instance, (Function4)(singleItemMaker::create));
            });
        }

        public Codec<T> codec() {
            return this.codec;
        }

        public T fromNetwork(FriendlyByteBuf friendlyByteBuf) {
            String string = friendlyByteBuf.readUtf();
            Ingredient ingredient = Ingredient.fromNetwork(friendlyByteBuf);
            ItemStack itemStack = friendlyByteBuf.readItem();
            return this.factory.create(string, ingredient, itemStack.getItem(), itemStack.getCount());
        }

        public void toNetwork(FriendlyByteBuf friendlyByteBuf, T singleItemRecipe) {
            friendlyByteBuf.writeUtf(singleItemRecipe.group);
            singleItemRecipe.ingredient.toNetwork(friendlyByteBuf);
            friendlyByteBuf.writeItem(singleItemRecipe.result);
        }

        interface SingleItemMaker<T extends SingleItemRecipe> {
            T create(String var1, Ingredient var2, Item var3, int var4);
        }
    }
}

