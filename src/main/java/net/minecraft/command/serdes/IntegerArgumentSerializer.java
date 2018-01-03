package net.minecraft.command.serdes;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.network.PacketByteBuf;

public class IntegerArgumentSerializer implements ArgumentSerializer<IntegerArgumentType> {
    public void serialize(IntegerArgumentType integerArgumentType, PacketByteBuf packetByteBuf) {
        boolean bl = integerArgumentType.getMinimum() != Integer.MIN_VALUE;
        boolean bl2 = integerArgumentType.getMaximum() != Integer.MAX_VALUE;
        packetByteBuf.writeByte(BrigadierArgumentSerializers.minMaxFlags(bl, bl2));
        if (bl) {
            packetByteBuf.writeInt(integerArgumentType.getMinimum());
        }

        if (bl2) {
            packetByteBuf.writeInt(integerArgumentType.getMaximum());
        }
    }

    public IntegerArgumentType deserialize(PacketByteBuf packetByteBuf) {
        byte b = packetByteBuf.readByte();
        int i = BrigadierArgumentSerializers.hasMin(b) ? packetByteBuf.readInt() : Integer.MIN_VALUE;
        int j = BrigadierArgumentSerializers.hasMax(b) ? packetByteBuf.readInt() : Integer.MAX_VALUE;
        return IntegerArgumentType.integer(i, j);
    }

    public void serialize(IntegerArgumentType integerArgumentType, JsonObject jsonObject) {
        if (integerArgumentType.getMinimum() != Integer.MIN_VALUE) {
            jsonObject.addProperty("min", integerArgumentType.getMinimum());
        }

        if (integerArgumentType.getMaximum() != Integer.MAX_VALUE) {
            jsonObject.addProperty("max", integerArgumentType.getMaximum());
        }
    }
}

