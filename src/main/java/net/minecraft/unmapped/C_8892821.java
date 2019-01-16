package net.minecraft.unmapped;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.crafting.recipe.SmeltingRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;

public class C_8892821<T extends SmeltingRecipe> implements RecipeSerializers<T> {
    private final int f_1097902;
    private final C_8892821.C_6806105<T> f_5482799;

    public C_8892821(C_8892821.C_6806105<T> c_6806105, int i) {
        this.f_1097902 = i;
        this.f_5482799 = c_6806105;
    }

    public T m_8812232(Identifier identifier, JsonObject jsonObject) {
        String string = JsonUtils.getStringOrDefault(jsonObject, "group", "");
        JsonElement jsonElement = JsonUtils.hasJsonArray(jsonObject, "ingredient")
            ? JsonUtils.getJsonArray(jsonObject, "ingredient")
            : JsonUtils.getJsonObject(jsonObject, "ingredient");
        Ingredient ingredient = Ingredient.fromJson(jsonElement);
        String string2 = JsonUtils.getString(jsonObject, "result");
        Identifier identifier2 = new Identifier(string2);
        if (!Registry.ITEM.containsKey(identifier2)) {
            throw new IllegalStateException("Item: " + string2 + " does not exist");
        }

        ItemStack itemStack = new ItemStack(Registry.ITEM.getOrDefault(identifier2));
        float f = JsonUtils.getFloatOrDefault(jsonObject, "experience", 0.0F);
        int i = JsonUtils.getIntegerOrDefault(jsonObject, "cookingtime", this.f_1097902);
        return this.f_5482799.create(identifier, string, ingredient, itemStack, f, i);
    }

    public T m_6124812(Identifier identifier, PacketByteBuf packetByteBuf) {
        String string = packetByteBuf.readString(32767);
        Ingredient ingredient = Ingredient.deserialize(packetByteBuf);
        ItemStack itemStack = packetByteBuf.readItem();
        float f = packetByteBuf.readFloat();
        int i = packetByteBuf.readVarInt();
        return this.f_5482799.create(identifier, string, ingredient, itemStack, f, i);
    }

    public void m_5623471(PacketByteBuf packetByteBuf, T smeltingRecipe) {
        packetByteBuf.writeString(smeltingRecipe.group);
        smeltingRecipe.ingredient.serialize(packetByteBuf);
        packetByteBuf.writeItem(smeltingRecipe.result);
        packetByteBuf.writeFloat(smeltingRecipe.xp);
        packetByteBuf.writeVarInt(smeltingRecipe.time);
    }

    interface C_6806105<T extends SmeltingRecipe> {
        T create(Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack, float f, int i);
    }
}

