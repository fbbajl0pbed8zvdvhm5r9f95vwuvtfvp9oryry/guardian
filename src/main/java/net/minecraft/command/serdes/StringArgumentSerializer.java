package net.minecraft.command.serdes;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType.StringType;
import net.minecraft.network.PacketByteBuf;

public class StringArgumentSerializer implements ArgumentSerializer<StringArgumentType> {
    public void serialize(StringArgumentType stringArgumentType, PacketByteBuf packetByteBuf) {
        packetByteBuf.writeEnum(stringArgumentType.getType());
    }

    public StringArgumentType deserialize(PacketByteBuf packetByteBuf) {
        StringType stringType = packetByteBuf.readEnum(StringType.class);
        switch (stringType) {
            case SINGLE_WORD:
                return StringArgumentType.word();
            case QUOTABLE_PHRASE:
                return StringArgumentType.string();
            case GREEDY_PHRASE:
            default:
                return StringArgumentType.greedyString();
        }
    }

    public void serialize(StringArgumentType stringArgumentType, JsonObject jsonObject) {
        switch (stringArgumentType.getType()) {
            case SINGLE_WORD:
                jsonObject.addProperty("type", "word");
                break;
            case QUOTABLE_PHRASE:
                jsonObject.addProperty("type", "phrase");
                break;
            case GREEDY_PHRASE:
            default:
                jsonObject.addProperty("type", "greedy");
        }
    }
}

