package net.minecraft;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class class_2828$class_5911 extends PlayerMoveC2SPacket {
    public class_2828$class_5911(boolean bl) {
        super(0.0, 0.0, 0.0, 0.0F, 0.0F, bl, false, false);
    }

    public static class_2828$class_5911 method_34224(PacketByteBuf packetByteBuf) {
        boolean bl = packetByteBuf.readUnsignedByte() != 0;
        return new class_2828$class_5911(bl);
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeByte(this.field_29179 ? 1 : 0);
    }
}

