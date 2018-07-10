package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;

public class QueryBlockEntityNbtC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int transactionId;
    private BlockPos pos;

    public QueryBlockEntityNbtC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public QueryBlockEntityNbtC2SPacket(int i, BlockPos blockPos) {
        this.transactionId = i;
        this.pos = blockPos;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.transactionId = packetByteBuf.readVarInt();
        this.pos = packetByteBuf.readBlockPos();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.transactionId);
        packetByteBuf.writeBlockPos(this.pos);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleQueryBlockEntityNbt(this);
    }

    public int getTransactionId() {
        return this.transactionId;
    }

    public BlockPos getPos() {
        return this.pos;
    }
}

