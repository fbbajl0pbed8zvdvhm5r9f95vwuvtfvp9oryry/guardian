package net.minecraft.command.serdes;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.network.PacketByteBuf;

public class FloatArgumentSerializer implements ArgumentSerializer<FloatArgumentType> {
    public void serialize(FloatArgumentType floatArgumentType, PacketByteBuf packetByteBuf) {
        boolean bl = floatArgumentType.getMinimum() != -Float.MAX_VALUE;
        boolean bl2 = floatArgumentType.getMaximum() != Float.MAX_VALUE;
        packetByteBuf.writeByte(BrigadierArgumentSerializers.minMaxFlags(bl, bl2));
        if (bl) {
            packetByteBuf.writeFloat(floatArgumentType.getMinimum());
        }

        if (bl2) {
            packetByteBuf.writeFloat(floatArgumentType.getMaximum());
        }
    }

    public FloatArgumentType deserialize(PacketByteBuf packetByteBuf) {
        byte b = packetByteBuf.readByte();
        float f = BrigadierArgumentSerializers.hasMin(b) ? packetByteBuf.readFloat() : -Float.MAX_VALUE;
        float g = BrigadierArgumentSerializers.hasMax(b) ? packetByteBuf.readFloat() : Float.MAX_VALUE;
        return FloatArgumentType.floatArg(f, g);
    }

    public void serialize(FloatArgumentType floatArgumentType, JsonObject jsonObject) {
        if (floatArgumentType.getMinimum() != -Float.MAX_VALUE) {
            jsonObject.addProperty("min", floatArgumentType.getMinimum());
        }

        if (floatArgumentType.getMaximum() != Float.MAX_VALUE) {
            jsonObject.addProperty("max", floatArgumentType.getMaximum());
        }
    }
}

