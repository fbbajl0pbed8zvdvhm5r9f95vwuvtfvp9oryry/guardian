package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlayerMoveC2SPacket extends Packet {
    public double x;
    public double minY;
    public double z;
    public double y;
    public float yaw;
    public float pitch;
    public boolean onGround;
    public boolean hasPos;
    public boolean hasAngles;

    public PlayerMoveC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerMoveC2SPacket(boolean var1) {
        this.onGround = var1;
    }

    public void handle(ServerPlayPacketHandler var1) {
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

