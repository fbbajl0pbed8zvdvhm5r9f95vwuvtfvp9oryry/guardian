package net.minecraft.commands.synchronization.brigadier;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.synchronization.ArgumentSerializer;
import net.minecraft.network.FriendlyByteBuf;

public class LongArgumentSerializer implements ArgumentSerializer<LongArgumentType> {
    public void serializeToNetwork(LongArgumentType argument, FriendlyByteBuf buffer) {
        boolean bl = argument.getMinimum() != Long.MIN_VALUE;
        boolean bl2 = argument.getMaximum() != Long.MAX_VALUE;
        buffer.writeByte(BrigadierArgumentSerializers.createNumberFlags(bl, bl2));
        if (bl) {
            buffer.writeLong(argument.getMinimum());
        }

        if (bl2) {
            buffer.writeLong(argument.getMaximum());
        }
    }

    public LongArgumentType deserializeFromNetwork(FriendlyByteBuf buffer) {
        byte b = buffer.readByte();
        long l = BrigadierArgumentSerializers.numberHasMin(b) ? buffer.readLong() : Long.MIN_VALUE;
        long m = BrigadierArgumentSerializers.numberHasMax(b) ? buffer.readLong() : Long.MAX_VALUE;
        return LongArgumentType.longArg(l, m);
    }

    public void serializeToJson(LongArgumentType argument, JsonObject json) {
        if (argument.getMinimum() != Long.MIN_VALUE) {
            json.addProperty("min", argument.getMinimum());
        }

        if (argument.getMaximum() != Long.MAX_VALUE) {
            json.addProperty("max", argument.getMaximum());
        }
    }
}

