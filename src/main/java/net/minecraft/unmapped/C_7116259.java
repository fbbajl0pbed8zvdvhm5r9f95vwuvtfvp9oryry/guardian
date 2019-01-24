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

public abstract class C_7116259 implements Recipe<Inventory> {
    protected final Ingredient ingredient;
    protected final ItemStack result;
    private final RecipeType<?> recipeType;
    private final RecipeSerializers<?> recipeSerializer;
    protected final Identifier location;
    protected final String group;

    public C_7116259(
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

    public static class C_3429756<T extends C_7116259> implements RecipeSerializers<T> {
        final C_7116259.C_3429756.C_0659647<T> f_6055388;

        protected C_3429756(C_7116259.C_3429756.C_0659647<T> c_0659647) {
            this.f_6055388 = c_0659647;
        }

        public T m_8812232(Identifier identifier, JsonObject jsonObject) {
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
            return this.f_6055388.create(identifier, string, ingredient, itemStack);
        }

        public T m_6124812(Identifier identifier, PacketByteBuf packetByteBuf) {
            String string = packetByteBuf.readString(32767);
            Ingredient ingredient = Ingredient.deserialize(packetByteBuf);
            ItemStack itemStack = packetByteBuf.readItem();
            return this.f_6055388.create(identifier, string, ingredient, itemStack);
        }

        public void m_5623471(PacketByteBuf packetByteBuf, T c_7116259) {
            packetByteBuf.writeString(c_7116259.group);
            c_7116259.ingredient.serialize(packetByteBuf);
            packetByteBuf.writeItem(c_7116259.result);
        }

        interface C_0659647<T extends C_7116259> {
            T create(Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack);
        }
    }
}

