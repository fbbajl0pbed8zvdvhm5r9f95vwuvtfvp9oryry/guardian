package net.minecraft.network.packet.s2c.play;

import io.netty.buffer.PooledByteBufAllocator;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.chunk.WorldChunk;

public class WorldChunksS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int[] chunkX;
    private int[] chunkZ;
    private int[] sections;
    private boolean light;
    private PacketByteBuf data;

    public WorldChunksS2CPacket() {
    }

    public WorldChunksS2CPacket(List<WorldChunk> list) {
        int i = list.size();
        this.chunkX = new int[i];
        this.chunkZ = new int[i];
        this.sections = new int[i];
        this.light = !list.get(0).getWorld().dimension.hasNoSky();
        this.data = heapBuffer(i);

        for (int j = 0; j < i; j++) {
            WorldChunk worldChunk = list.get(j);
            this.chunkX[j] = worldChunk.chunkX;
            this.chunkZ[j] = worldChunk.chunkZ;
            this.sections[j] = WorldChunkS2CPacket.writeChunkData(this.data, worldChunk, true, this.light, 65535);
        }
    }

    public static PacketByteBuf heapBuffer(int i) {
        int j = WorldChunkS2CPacket.findBufferSize(Integer.bitCount(65535), true, true);
        return new PacketByteBuf(PooledByteBufAllocator.DEFAULT.heapBuffer(i * j, 10 * j));
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.light = packetByteBuf.readBoolean();
        this.chunkX = packetByteBuf.m_57595490();
        this.chunkZ = packetByteBuf.m_57595490();
        this.sections = packetByteBuf.m_57595490();
        this.data = heapBuffer(this.sections.length);
        int i = packetByteBuf.readVarInt();
        packetByteBuf.readBytes(this.data, i);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBoolean(this.light);
        packetByteBuf.m_97443047(this.chunkX);
        packetByteBuf.m_97443047(this.chunkZ);
        packetByteBuf.m_97443047(this.sections);
        packetByteBuf.writeVarInt(this.data.readableBytes());
        packetByteBuf.writeBytes(this.data);
        this.data.release();
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleWorldChunks(this);
    }

    @Environment(EnvType.CLIENT)
    public int getChunkX(int i) {
        return this.chunkX[i];
    }

    @Environment(EnvType.CLIENT)
    public int getChunkZ(int i) {
        return this.chunkZ[i];
    }

    @Environment(EnvType.CLIENT)
    public int getChunkCount() {
        return this.chunkX.length;
    }

    @Environment(EnvType.CLIENT)
    public PacketByteBuf getData() {
        return this.data;
    }

    @Environment(EnvType.CLIENT)
    public int getSections(int i) {
        return this.sections[i];
    }
}

