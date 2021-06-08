package net.minecraft.commands.synchronization.brigadier;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.synchronization.ArgumentSerializer;
import net.minecraft.network.FriendlyByteBuf;

public class DoubleArgumentSerializer implements ArgumentSerializer<DoubleArgumentType> {
    public void serializeToNetwork(DoubleArgumentType argument, FriendlyByteBuf buffer) {
        boolean bl = argument.getMinimum() != -Double.MAX_VALUE;
        boolean bl2 = argument.getMaximum() != Double.MAX_VALUE;
        buffer.writeByte(BrigadierArgumentSerializers.createNumberFlags(bl, bl2));
        if (bl) {
            buffer.writeDouble(argument.getMinimum());
        }

        if (bl2) {
            buffer.writeDouble(argument.getMaximum());
        }
    }

    public DoubleArgumentType deserializeFromNetwork(FriendlyByteBuf buffer) {
        byte b = buffer.readByte();
        double d = BrigadierArgumentSerializers.numberHasMin(b) ? buffer.readDouble() : -Double.MAX_VALUE;
        double e = BrigadierArgumentSerializers.numberHasMax(b) ? buffer.readDouble() : Double.MAX_VALUE;
        return DoubleArgumentType.doubleArg(d, e);
    }

    public void serializeToJson(DoubleArgumentType doubleArgumentType, JsonObject jsonObject) {
        if (doubleArgumentType.getMinimum() != -Double.MAX_VALUE) {
            jsonObject.addProperty("min", doubleArgumentType.getMinimum());
        }

        if (doubleArgumentType.getMaximum() != Double.MAX_VALUE) {
            jsonObject.addProperty("max", doubleArgumentType.getMaximum());
        }
    }
}

