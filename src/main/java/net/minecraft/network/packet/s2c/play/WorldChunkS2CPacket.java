package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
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
    private WorldChunkS2CPacket.ChunkData data;
    private boolean full;

    public WorldChunkS2CPacket() {
    }

    public WorldChunkS2CPacket(WorldChunk worldChunk, boolean bl, int i) {
        this.chunkX = worldChunk.chunkX;
        this.chunkZ = worldChunk.chunkZ;
        this.full = bl;
        this.data = writeChunkData(worldChunk, bl, !worldChunk.getWorld().dimension.hasNoSky(), i);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.chunkX = packetByteBuf.readInt();
        this.chunkZ = packetByteBuf.readInt();
        this.full = packetByteBuf.readBoolean();
        this.data = new WorldChunkS2CPacket.ChunkData();
        this.data.sections = packetByteBuf.readShort();
        this.data.bytes = packetByteBuf.readByteArray();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.chunkX);
        packetByteBuf.writeInt(this.chunkZ);
        packetByteBuf.writeBoolean(this.full);
        packetByteBuf.writeShort((short)(this.data.sections & 65535));
        packetByteBuf.writeByteArray(this.data.bytes);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleWorldChunk(this);
    }

    @Environment(EnvType.CLIENT)
    public byte[] getChunkData() {
        return this.data.bytes;
    }

    protected static int findBufferSize(int i, boolean bl, boolean bl2) {
        int j = i * 2 * 16 * 16 * 16;
        int k = i * 16 * 16 * 16 / 2;
        int l = bl ? i * 16 * 16 * 16 / 2 : 0;
        int m = bl2 ? 256 : 0;
        return j + k + l + m;
    }

    public static WorldChunkS2CPacket.ChunkData writeChunkData(WorldChunk worldChunk, boolean bl, boolean bl2, int i) {
        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        WorldChunkS2CPacket.ChunkData chunkData = new WorldChunkS2CPacket.ChunkData();
        List<WorldChunkSection> list = Lists.newArrayList();

        for (int j = 0; j < worldChunkSections.length; j++) {
            WorldChunkSection worldChunkSection = worldChunkSections[j];
            if (worldChunkSection != null && (!bl || !worldChunkSection.isEmpty()) && (i & 1 << j) != 0) {
                chunkData.sections |= 1 << j;
                list.add(worldChunkSection);
            }
        }

        chunkData.bytes = new byte[findBufferSize(Integer.bitCount(chunkData.sections), bl2, bl)];
        int k = 0;

        for (WorldChunkSection worldChunkSection2 : list) {
            char[] cs = worldChunkSection2.getBlockStates();

            for (char c : cs) {
                chunkData.bytes[k++] = (byte)(c & 0xFF);
                chunkData.bytes[k++] = (byte)(c >> '\b' & 0xFF);
            }
        }

        for (WorldChunkSection worldChunkSection3 : list) {
            k = arrayCopy(worldChunkSection3.getBlockLightStorage().getData(), chunkData.bytes, k);
        }

        if (bl2) {
            for (WorldChunkSection worldChunkSection4 : list) {
                k = arrayCopy(worldChunkSection4.getSkyLightStorage().getData(), chunkData.bytes, k);
            }
        }

        if (bl) {
            arrayCopy(worldChunk.getBiomes(), chunkData.bytes, k);
        }

        return chunkData;
    }

    private static int arrayCopy(byte[] bs, byte[] cs, int i) {
        System.arraycopy(bs, 0, cs, i, bs.length);
        return i + bs.length;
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
        return this.data.sections;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFull() {
        return this.full;
    }

    public static class ChunkData {
        public byte[] bytes;
        public int sections;
    }
}

