package net.minecraft.network.packet.c2s.play;

import net.minecraft.class_2055;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ClientStatusC2SPacket extends Packet {
    private class_2055 field_8763;

    public ClientStatusC2SPacket() {
    }

    public ClientStatusC2SPacket(class_2055 var1) {
        this.field_8763 = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_8763 = class_2055.method_7956()[var1.readByte() % class_2055.method_7956().length];
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(class_2055.method_7957(this.field_8763));
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onClientStatus(this);
    }

    public class_2055 method_7955() {
        return this.field_8763;
    }
}

