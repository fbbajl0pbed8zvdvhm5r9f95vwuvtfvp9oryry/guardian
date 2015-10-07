package net.minecraft.network.packet.s2c.play;

import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;

public class WorldChunkS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int chunkX;
    private int chunkZ;
    private int sections;
    private PacketByteBuf data;
    private boolean full;

    public WorldChunkS2CPacket() {
    }

    public WorldChunkS2CPacket(WorldChunk worldChunk, boolean bl, int i) {
        this.chunkX = worldChunk.chunkX;
        this.chunkZ = worldChunk.chunkZ;
        this.full = bl;
        this.data = m_93433216(1, i);
        this.sections = writeChunkData(this.data, worldChunk, bl, !worldChunk.getWorld().dimension.hasNoSky(), i);
    }

    public static PacketByteBuf m_93433216(int i, int j) {
        int k = findBufferSize(Integer.bitCount(j), true, true);
        return new PacketByteBuf(Unpooled.buffer(i * k, i * k));
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.chunkX = packetByteBuf.readInt();
        this.chunkZ = packetByteBuf.readInt();
        this.full = packetByteBuf.readBoolean();
        this.sections = packetByteBuf.readVarInt();
        this.data = m_93433216(1, this.sections);
        int i = packetByteBuf.readVarInt();
        packetByteBuf.readBytes(this.data, i);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.chunkX);
        packetByteBuf.writeInt(this.chunkZ);
        packetByteBuf.writeBoolean(this.full);
        packetByteBuf.writeVarInt(this.sections);
        packetByteBuf.writeVarInt(this.data.readableBytes());
        packetByteBuf.writeBytes(this.data);
        this.data.resetReaderIndex();
    }

    @Override
    protected void finalize() throws Throwable {
        super.finalize();
        this.data.release();
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleWorldChunk(this);
    }

    @Environment(EnvType.CLIENT)
    public PacketByteBuf getReadBuffer() {
        return this.data;
    }

    protected static int findBufferSize(int i, boolean bl, boolean bl2) {
        int j = 256;
        int k = 4096;
        int l = i * 3 * 4096 / 2;
        int m = i * 2 * 3 * 4096;
        int n = i * 4096 / 2;
        int o = bl ? i * 4096 / 2 : 0;
        int p = bl2 ? 256 : 0;
        return m + l + n + o + p;
    }

    public static int writeChunkData(PacketByteBuf packetByteBuf, WorldChunk worldChunk, boolean bl, boolean bl2, int i) {
        int j = 0;
        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        int k = 0;

        for (int l = worldChunkSections.length; k < l; k++) {
            WorldChunkSection worldChunkSection = worldChunkSections[k];
            if (worldChunkSection != WorldChunk.EMPTY && (!bl || !worldChunkSection.isEmpty()) && (i & 1 << k) != 0) {
                j |= 1 << k;
                worldChunkSection.getBlockStateStorage().write(packetByteBuf);
                packetByteBuf.writeBytes(worldChunkSection.getBlockLightStorage().getData());
                if (bl2) {
                    packetByteBuf.writeBytes(worldChunkSection.getSkyLightStorage().getData());
                }
            }
        }

        if (bl) {
            packetByteBuf.writeBytes(worldChunk.getBiomes());
        }

        return j;
    }

    @Environment(EnvType.CLIENT)
    public int getChunkX() {
        return this.chunkX;
    }

    @Environment(EnvType.CLIENT)
    public int getChunkZ() {
        return this.chunkZ;
    }

    @Environment(EnvType.CLIENT)
    public int getSections() {
        return this.sections;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFull() {
        return this.full;
    }
}

