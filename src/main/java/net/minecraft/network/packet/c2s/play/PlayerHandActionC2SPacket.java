package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class PlayerHandActionC2SPacket implements Packet<ServerPlayPacketHandler> {
    private BlockPos pos;
    private Direction face;
    private PlayerHandActionC2SPacket.Action action;

    public PlayerHandActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerHandActionC2SPacket(PlayerHandActionC2SPacket.Action action, BlockPos blockPos, Direction direction) {
        this.action = action;
        this.pos = blockPos.immutable();
        this.face = direction;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.action = packetByteBuf.readEnum(PlayerHandActionC2SPacket.Action.class);
        this.pos = packetByteBuf.readBlockPos();
        this.face = Direction.byId(packetByteBuf.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.action);
        packetByteBuf.writeBlockPos(this.pos);
        packetByteBuf.writeByte(this.face.getId());
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlayerHandAction(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Direction getFace() {
        return this.face;
    }

    public PlayerHandActionC2SPacket.Action getAction() {
        return this.action;
    }

    public enum Action {
        START_DESTROY_BLOCK,
        ABORT_DESTROY_BLOCK,
        STOP_DESTROY_BLOCK,
        DROP_ALL_ITEMS,
        DROP_ITEM,
        RELEASE_USE_ITEM,
        SWAP_HELD_ITEMS;
    }
}

