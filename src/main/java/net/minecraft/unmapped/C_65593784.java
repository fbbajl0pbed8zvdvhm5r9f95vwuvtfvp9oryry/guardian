package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.command.serdes.ArgumentSerializer;
import net.minecraft.command.serdes.BrigadierArgumentSerializers;
import net.minecraft.network.PacketByteBuf;

public class C_65593784 implements ArgumentSerializer<LongArgumentType> {
    public void m_94852620(LongArgumentType longArgumentType, PacketByteBuf packetByteBuf) {
        boolean bl = longArgumentType.getMinimum() != Long.MIN_VALUE;
        boolean bl2 = longArgumentType.getMaximum() != Long.MAX_VALUE;
        packetByteBuf.writeByte(BrigadierArgumentSerializers.minMaxFlags(bl, bl2));
        if (bl) {
            packetByteBuf.writeLong(longArgumentType.getMinimum());
        }

        if (bl2) {
            packetByteBuf.writeLong(longArgumentType.getMaximum());
        }
    }

    public LongArgumentType m_09199393(PacketByteBuf packetByteBuf) {
        byte b = packetByteBuf.readByte();
        long l = BrigadierArgumentSerializers.hasMin(b) ? packetByteBuf.readLong() : Long.MIN_VALUE;
        long m = BrigadierArgumentSerializers.hasMax(b) ? packetByteBuf.readLong() : Long.MAX_VALUE;
        return LongArgumentType.longArg(l, m);
    }

    public void m_80317329(LongArgumentType longArgumentType, JsonObject jsonObject) {
        if (longArgumentType.getMinimum() != Long.MIN_VALUE) {
            jsonObject.addProperty("min", longArgumentType.getMinimum());
        }

        if (longArgumentType.getMaximum() != Long.MAX_VALUE) {
            jsonObject.addProperty("max", longArgumentType.getMaximum());
        }
    }
}

