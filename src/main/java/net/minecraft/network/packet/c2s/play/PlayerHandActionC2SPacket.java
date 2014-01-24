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
    private PlayerHandActionC2SPacket__Action action;

    public PlayerHandActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerHandActionC2SPacket(PlayerHandActionC2SPacket__Action var1, BlockPos var2, Direction var3) {
        this.action = var1;
        this.pos = var2;
        this.face = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.action = PlayerHandActionC2SPacket__Action.byId(var1.readUnsignedByte());
        this.pos = var1.readBlockPos();
        this.face = Direction.byId(var1.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(PlayerHandActionC2SPacket__Action.m_69955715(this.action));
        var1.writeBlockPos(this.pos);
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

    public PlayerHandActionC2SPacket__Action getAction() {
        return this.action;
    }
}

