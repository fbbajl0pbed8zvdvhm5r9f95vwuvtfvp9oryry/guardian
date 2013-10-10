package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityAnimationS2CPacket extends Packet {
    public int id;
    public int action;

    public EntityAnimationS2CPacket() {
    }

    public EntityAnimationS2CPacket(Entity var1, int var2) {
        this.id = var1.getNetworkId();
        this.action = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.action = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.action);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityAnimation(this);
    }

    @Override
    public String asString() {
        return String.format("id=%d, type=%d", this.id, this.action);
    }
}

