package net.minecraft.command.serdes;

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
}

