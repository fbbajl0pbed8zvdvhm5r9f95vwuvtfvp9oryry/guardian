package net.minecraft.commands.synchronization.brigadier;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.commands.synchronization.ArgumentSerializer;
import net.minecraft.network.FriendlyByteBuf;

public class FloatArgumentSerializer implements ArgumentSerializer<FloatArgumentType> {
    public void serializeToNetwork(FloatArgumentType argument, FriendlyByteBuf buffer) {
        boolean bl = argument.getMinimum() != -Float.MAX_VALUE;
        boolean bl2 = argument.getMaximum() != Float.MAX_VALUE;
        buffer.writeByte(BrigadierArgumentSerializers.createNumberFlags(bl, bl2));
        if (bl) {
            buffer.writeFloat(argument.getMinimum());
        }

        if (bl2) {
            buffer.writeFloat(argument.getMaximum());
        }
    }

    public FloatArgumentType deserializeFromNetwork(FriendlyByteBuf buffer) {
        byte b = buffer.readByte();
        float f = BrigadierArgumentSerializers.numberHasMin(b) ? buffer.readFloat() : -Float.MAX_VALUE;
        float g = BrigadierArgumentSerializers.numberHasMax(b) ? buffer.readFloat() : Float.MAX_VALUE;
        return FloatArgumentType.floatArg(f, g);
    }

    public void serializeToJson(FloatArgumentType floatArgumentType, JsonObject jsonObject) {
        if (floatArgumentType.getMinimum() != -Float.MAX_VALUE) {
            jsonObject.addProperty("min", floatArgumentType.getMinimum());
        }

        if (floatArgumentType.getMaximum() != Float.MAX_VALUE) {
            jsonObject.addProperty("max", floatArgumentType.getMaximum());
        }
    }
}

