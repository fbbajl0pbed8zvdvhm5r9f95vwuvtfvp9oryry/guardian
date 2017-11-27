package net.minecraft.crafting.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;

public interface RecipeSerializer<T extends Recipe> {
    T fromJson(Identifier identifier, JsonObject jsonObject);

    T deserialize(Identifier identifier, PacketByteBuf packetByteBuf);

    void serialize(PacketByteBuf packetByteBuf, T recipe);

    String getName();
}

