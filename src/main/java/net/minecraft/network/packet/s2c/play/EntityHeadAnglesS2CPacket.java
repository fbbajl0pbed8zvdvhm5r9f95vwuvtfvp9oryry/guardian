package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityHeadAnglesS2CPacket extends Packet {
    public int id;
    public byte headYaw;

    public EntityHeadAnglesS2CPacket() {
    }

    public EntityHeadAnglesS2CPacket(int var1, byte var2) {
        this.id = var1;
        this.headYaw = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.headYaw = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.headYaw);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityHeadAngles(this);
    }

    @Override
    public String asString() {
        return String.format("id=%d, rot=%d", this.id, this.headYaw);
    }
}

