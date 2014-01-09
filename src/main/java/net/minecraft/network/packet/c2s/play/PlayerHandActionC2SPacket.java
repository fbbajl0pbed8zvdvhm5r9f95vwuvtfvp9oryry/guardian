package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class PlayerHandActionC2SPacket extends Packet {
    private BlockPos pos;
    private Direction face;
    private int action;

    public PlayerHandActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerHandActionC2SPacket(int var1, BlockPos var2, Direction var3) {
        this.action = var1;
        this.pos = var2;
        this.face = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.action = var1.readUnsignedByte();
        int var2 = var1.readInt();
        short var3 = var1.readUnsignedByte();
        int var4 = var1.readInt();
        this.pos = new BlockPos(var2, var3, var4);
        this.face = Direction.byId(var1.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.action);
        var1.writeInt(this.pos.getX());
        var1.writeByte(this.pos.getY());
        var1.writeInt(this.pos.getZ());
        var1.writeByte(this.face.getId());
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handlePlayerHandAction(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Direction getFace() {
        return this.face;
    }

    public int getAction() {
        return this.action;
    }
}

