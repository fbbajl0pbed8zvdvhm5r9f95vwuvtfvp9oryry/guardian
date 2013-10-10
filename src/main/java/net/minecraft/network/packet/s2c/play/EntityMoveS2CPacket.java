package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityMoveS2CPacket extends Packet {
    public int id;
    public byte dx;
    public byte dy;
    public byte dz;
    public byte yaw;
    public byte pitch;
    public boolean hasAngles;

    public EntityMoveS2CPacket() {
    }

    public EntityMoveS2CPacket(int var1) {
        this.id = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityMove(this);
    }

    @Override
    public String asString() {
        return String.format("id=%d", this.id);
    }

    @Override
    public String toString() {
        return "Entity_" + super.toString();
    }
}

