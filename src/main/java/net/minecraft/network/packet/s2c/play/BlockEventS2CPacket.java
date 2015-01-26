package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;

public class BlockEventS2CPacket implements Packet<ClientPlayPacketHandler> {
    private BlockPos pos;
    private int type;
    private int data;
    private Block block;

    public BlockEventS2CPacket() {
    }

    public BlockEventS2CPacket(BlockPos blockPos, Block block, int i, int j) {
        this.pos = blockPos;
        this.type = i;
        this.data = j;
        this.block = block;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.pos = packetByteBuf.readBlockPos();
        this.type = packetByteBuf.readUnsignedByte();
        this.data = packetByteBuf.readUnsignedByte();
        this.block = Block.byId(packetByteBuf.readVarInt() & 4095);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.pos);
        packetByteBuf.writeByte(this.type);
        packetByteBuf.writeByte(this.data);
        packetByteBuf.writeVarInt(Block.getId(this.block) & 4095);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleBlockEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public int getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public int getData() {
        return this.data;
    }

    @Environment(EnvType.CLIENT)
    public Block getBlock() {
        return this.block;
    }
}

