package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;

public class BlockMiningProgressS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private BlockPos pos;
    private int progress;

    public BlockMiningProgressS2CPacket() {
    }

    public BlockMiningProgressS2CPacket(int i, BlockPos blockPos, int j) {
        this.id = i;
        this.pos = blockPos;
        this.progress = j;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.pos = packetByteBuf.readBlockPos();
        this.progress = packetByteBuf.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeBlockPos(this.pos);
        packetByteBuf.writeByte(this.progress);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleBlockMiningProgress(this);
    }

    @Environment(EnvType.CLIENT)
    public int getPlayerId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public int getProgress() {
        return this.progress;
    }
}

