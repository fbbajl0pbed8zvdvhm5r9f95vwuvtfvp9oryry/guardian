package net.minecraft.commands.synchronization.brigadier;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.synchronization.ArgumentSerializer;
import net.minecraft.network.FriendlyByteBuf;

public class IntegerArgumentSerializer implements ArgumentSerializer<IntegerArgumentType> {
    public void serializeToNetwork(IntegerArgumentType argument, FriendlyByteBuf buffer) {
        boolean bl = argument.getMinimum() != Integer.MIN_VALUE;
        boolean bl2 = argument.getMaximum() != Integer.MAX_VALUE;
        buffer.writeByte(BrigadierArgumentSerializers.createNumberFlags(bl, bl2));
        if (bl) {
            buffer.writeInt(argument.getMinimum());
        }

        if (bl2) {
            buffer.writeInt(argument.getMaximum());
        }
    }

    public IntegerArgumentType deserializeFromNetwork(FriendlyByteBuf buffer) {
        byte b = buffer.readByte();
        int i = BrigadierArgumentSerializers.numberHasMin(b) ? buffer.readInt() : Integer.MIN_VALUE;
        int j = BrigadierArgumentSerializers.numberHasMax(b) ? buffer.readInt() : Integer.MAX_VALUE;
        return IntegerArgumentType.integer(i, j);
    }

    public void serializeToJson(IntegerArgumentType integerArgumentType, JsonObject jsonObject) {
        if (integerArgumentType.getMinimum() != Integer.MIN_VALUE) {
            jsonObject.addProperty("min", integerArgumentType.getMinimum());
        }

        if (integerArgumentType.getMaximum() != Integer.MAX_VALUE) {
            jsonObject.addProperty("max", integerArgumentType.getMaximum());
        }
    }
}

