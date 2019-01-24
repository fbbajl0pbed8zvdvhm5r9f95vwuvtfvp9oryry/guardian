package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;

public abstract class C_81964429 implements Recipe<Inventory> {
    protected final Ingredient ingredient;
    protected final ItemStack result;
    private final RecipeType<?> recipeType;
    private final RecipeSerializers<?> recipeSerializer;
    protected final Identifier location;
    protected final String group;

    public C_81964429(
        RecipeType<?> recipeType, RecipeSerializers<?> recipeSerializers, Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack
    ) {
        this.recipeType = recipeType;
        this.recipeSerializer = recipeSerializers;
        this.location = identifier;
        this.group = string;
        this.ingredient = ingredient;
        this.result = itemStack;
    }

    @Override
    public RecipeType<?> getRecipeType() {
        return this.recipeType;
    }

    @Override
    public RecipeSerializers<?> getSerializer() {
        return this.recipeSerializer;
    }

    @Override
    public Identifier getId() {
        return this.location;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getGroup() {
        return this.group;
    }

    @Override
    public ItemStack getResult() {
        return this.result;
    }

    @Override
    public DefaultedList<Ingredient> getIngredients() {
        DefaultedList<Ingredient> defaultedList = DefaultedList.ofNull();
        defaultedList.add(this.ingredient);
        return defaultedList;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return true;
    }

    @Override
    public ItemStack getResult(Inventory inventory) {
        return this.result.copy();
    }

    public static class C_82334052<T extends C_81964429> implements RecipeSerializers<T> {
        final C_81964429.C_82334052.C_62536636<T> f_79771720;

        protected C_82334052(C_81964429.C_82334052.C_62536636<T> c_62536636) {
            this.f_79771720 = c_62536636;
        }

        public T m_25437233(Identifier identifier, JsonObject jsonObject) {
            String string = JsonUtils.getStringOrDefault(jsonObject, "group", "");
            Ingredient ingredient;
            if (JsonUtils.hasJsonArray(jsonObject, "ingredient")) {
                ingredient = Ingredient.fromJson(JsonUtils.getJsonArray(jsonObject, "ingredient"));
            } else {
                ingredient = Ingredient.fromJson(JsonUtils.getJsonObject(jsonObject, "ingredient"));
            }

            String string2 = JsonUtils.getString(jsonObject, "result");
            int i = JsonUtils.getInteger(jsonObject, "count");
            ItemStack itemStack = new ItemStack(Registry.ITEM.getOrDefault(new Identifier(string2)), i);
            return this.f_79771720.m_89874492(identifier, string, ingredient, itemStack);
        }

        public T m_49235244(Identifier identifier, PacketByteBuf packetByteBuf) {
            String string = packetByteBuf.readString(32767);
            Ingredient ingredient = Ingredient.deserialize(packetByteBuf);
            ItemStack itemStack = packetByteBuf.readItem();
            return this.f_79771720.m_89874492(identifier, string, ingredient, itemStack);
        }

        public void m_38313169(PacketByteBuf packetByteBuf, T c_81964429) {
            packetByteBuf.writeString(c_81964429.group);
            c_81964429.ingredient.serialize(packetByteBuf);
            packetByteBuf.writeItem(c_81964429.result);
        }

        interface C_62536636<T extends C_81964429> {
            T m_89874492(Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack);
        }
    }
}

