package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerMoveS2CPacket extends Packet {
    public double x;
    public double minY;
    public double z;
    public double y;
    public float yaw;
    public float pitch;
    public boolean onGround;
    public boolean hasPos;
    public boolean hasAngles;

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerMove(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.onGround = var1.readUnsignedByte() != 0;
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.onGround ? 1 : 0);
    }
}

