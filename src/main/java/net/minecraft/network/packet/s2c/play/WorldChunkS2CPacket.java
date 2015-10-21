package net.minecraft.network.packet.s2c.play;

import io.netty.buffer.ByteBuf;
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
    private byte[] data;
    private boolean full;

    public WorldChunkS2CPacket() {
    }

    public WorldChunkS2CPacket(WorldChunk worldChunk, boolean bl, int i) {
        this.chunkX = worldChunk.chunkX;
        this.chunkZ = worldChunk.chunkZ;
        this.full = bl;
        boolean bl2 = !worldChunk.getWorld().dimension.hasNoSky();
        this.data = new byte[findBufferSize(worldChunk, bl, bl2, i)];
        this.sections = writeChunkData(new PacketByteBuf(this.getWriteBuffer()), worldChunk, bl, bl2, i);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.chunkX = packetByteBuf.readInt();
        this.chunkZ = packetByteBuf.readInt();
        this.full = packetByteBuf.readBoolean();
        this.sections = packetByteBuf.readVarInt();
        int i = packetByteBuf.readVarInt();
        if (i > 2097152) {
            throw new RuntimeException("Chunk Packet trying to allocate too much memory on read.");
        }

        this.data = new byte[i];
        packetByteBuf.readBytes(this.data);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.chunkX);
        packetByteBuf.writeInt(this.chunkZ);
        packetByteBuf.writeBoolean(this.full);
        packetByteBuf.writeVarInt(this.sections);
        packetByteBuf.writeVarInt(this.data.length);
        packetByteBuf.writeBytes(this.data);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleWorldChunk(this);
    }

    @Environment(EnvType.CLIENT)
    public PacketByteBuf getReadBuffer() {
        return new PacketByteBuf(Unpooled.wrappedBuffer(this.data));
    }

    private ByteBuf getWriteBuffer() {
        ByteBuf byteBuf = Unpooled.wrappedBuffer(this.data);
        byteBuf.writerIndex(0);
        return byteBuf;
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

    protected static int findBufferSize(WorldChunk worldChunk, boolean bl, boolean bl2, int i) {
        int j = 0;
        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        int k = 0;

        for (int l = worldChunkSections.length; k < l; k++) {
            WorldChunkSection worldChunkSection = worldChunkSections[k];
            if (worldChunkSection != WorldChunk.EMPTY && (!bl || !worldChunkSection.isEmpty()) && (i & 1 << k) != 0) {
                j += worldChunkSection.getBlockStateStorage().getSerializedSize();
                j += worldChunkSection.getBlockLightStorage().getData().length;
                if (bl2) {
                    j += worldChunkSection.getSkyLightStorage().getData().length;
                }
            }
        }

        if (bl) {
            j += worldChunk.getBiomes().length;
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

