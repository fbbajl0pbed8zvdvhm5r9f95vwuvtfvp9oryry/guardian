package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityEventS2CPacket extends Packet {
    public int id;
    public byte event;

    public EntityEventS2CPacket() {
    }

    public EntityEventS2CPacket(int var1, byte var2) {
        this.id = var1;
        this.event = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.event = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.event);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityEvent(this);
    }
}

