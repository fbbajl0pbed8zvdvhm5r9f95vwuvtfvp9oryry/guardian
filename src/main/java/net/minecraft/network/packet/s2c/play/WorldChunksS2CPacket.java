package net.minecraft.network.packet.s2c.play;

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
    private WorldChunkS2CPacket.ChunkData[] data;
    private boolean light;

    public WorldChunksS2CPacket() {
    }

    public WorldChunksS2CPacket(List<WorldChunk> list) {
        int i = list.size();
        this.chunkX = new int[i];
        this.chunkZ = new int[i];
        this.data = new WorldChunkS2CPacket.ChunkData[i];
        this.light = !list.get(0).getWorld().dimension.hasNoSky();

        for (int j = 0; j < i; j++) {
            WorldChunk worldChunk = list.get(j);
            WorldChunkS2CPacket.ChunkData chunkData = WorldChunkS2CPacket.writeChunkData(worldChunk, true, this.light, 65535);
            this.chunkX[j] = worldChunk.chunkX;
            this.chunkZ[j] = worldChunk.chunkZ;
            this.data[j] = chunkData;
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.light = packetByteBuf.readBoolean();
        int i = packetByteBuf.readVarInt();
        this.chunkX = new int[i];
        this.chunkZ = new int[i];
        this.data = new WorldChunkS2CPacket.ChunkData[i];

        for (int j = 0; j < i; j++) {
            this.chunkX[j] = packetByteBuf.readInt();
            this.chunkZ[j] = packetByteBuf.readInt();
            this.data[j] = new WorldChunkS2CPacket.ChunkData();
            this.data[j].sections = packetByteBuf.readShort() & '\uffff';
            this.data[j].bytes = new byte[WorldChunkS2CPacket.findBufferSize(Integer.bitCount(this.data[j].sections), this.light, true)];
        }

        for (int k = 0; k < i; k++) {
            packetByteBuf.readBytes(this.data[k].bytes);
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBoolean(this.light);
        packetByteBuf.writeVarInt(this.data.length);

        for (int i = 0; i < this.chunkX.length; i++) {
            packetByteBuf.writeInt(this.chunkX[i]);
            packetByteBuf.writeInt(this.chunkZ[i]);
            packetByteBuf.writeShort((short)(this.data[i].sections & 65535));
        }

        for (int j = 0; j < this.chunkX.length; j++) {
            packetByteBuf.writeBytes(this.data[j].bytes);
        }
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
    public byte[] getData(int i) {
        return this.data[i].bytes;
    }

    @Environment(EnvType.CLIENT)
    public int getSections(int i) {
        return this.data[i].sections;
    }
}

