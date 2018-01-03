package net.minecraft.command.serdes;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.network.PacketByteBuf;

public class DoubleArgumentSerializer implements ArgumentSerializer<DoubleArgumentType> {
    public void serialize(DoubleArgumentType doubleArgumentType, PacketByteBuf packetByteBuf) {
        boolean bl = doubleArgumentType.getMinimum() != -Double.MAX_VALUE;
        boolean bl2 = doubleArgumentType.getMaximum() != Double.MAX_VALUE;
        packetByteBuf.writeByte(BrigadierArgumentSerializers.minMaxFlags(bl, bl2));
        if (bl) {
            packetByteBuf.writeDouble(doubleArgumentType.getMinimum());
        }

        if (bl2) {
            packetByteBuf.writeDouble(doubleArgumentType.getMaximum());
        }
    }

    public DoubleArgumentType deserialize(PacketByteBuf packetByteBuf) {
        byte b = packetByteBuf.readByte();
        double d = BrigadierArgumentSerializers.hasMin(b) ? packetByteBuf.readDouble() : -Double.MAX_VALUE;
        double e = BrigadierArgumentSerializers.hasMax(b) ? packetByteBuf.readDouble() : Double.MAX_VALUE;
        return DoubleArgumentType.doubleArg(d, e);
    }

    public void serialize(DoubleArgumentType doubleArgumentType, JsonObject jsonObject) {
        if (doubleArgumentType.getMinimum() != -Double.MAX_VALUE) {
            jsonObject.addProperty("min", doubleArgumentType.getMinimum());
        }

        if (doubleArgumentType.getMaximum() != Double.MAX_VALUE) {
            jsonObject.addProperty("max", doubleArgumentType.getMaximum());
        }
    }
}

