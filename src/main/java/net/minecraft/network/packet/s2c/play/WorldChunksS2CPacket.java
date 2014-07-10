package net.minecraft.network.packet.s2c.play;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.chunk.WorldChunk;

public class WorldChunksS2CPacket implements Packet {
    private int[] chunkX;
    private int[] chunkZ;
    private WorldChunkS2CPacket__ChunkData[] data;
    private boolean light;

    public WorldChunksS2CPacket() {
    }

    public WorldChunksS2CPacket(List var1) {
        int var2 = var1.size();
        this.chunkX = new int[var2];
        this.chunkZ = new int[var2];
        this.data = new WorldChunkS2CPacket__ChunkData[var2];
        this.light = !((WorldChunk)var1.get(0)).getWorld().dimension.hasNoSky();

        for (int var3 = 0; var3 < var2; var3++) {
            WorldChunk var4 = (WorldChunk)var1.get(var3);
            WorldChunkS2CPacket__ChunkData var5 = WorldChunkS2CPacket.writeChunkData(var4, true, this.light, 65535);
            this.chunkX[var3] = var4.chunkX;
            this.chunkZ[var3] = var4.chunkZ;
            this.data[var3] = var5;
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.light = var1.readBoolean();
        int var2 = var1.readVarInt();
        this.chunkX = new int[var2];
        this.chunkZ = new int[var2];
        this.data = new WorldChunkS2CPacket__ChunkData[var2];

        for (int var3 = 0; var3 < var2; var3++) {
            this.chunkX[var3] = var1.readInt();
            this.chunkZ[var3] = var1.readInt();
            this.data[var3] = new WorldChunkS2CPacket__ChunkData();
            this.data[var3].sections = var1.readShort() & '\uffff';
            this.data[var3].bytes = new byte[WorldChunkS2CPacket.findBufferSize(Integer.bitCount(this.data[var3].sections), this.light, true)];
        }

        for (int var4 = 0; var4 < var2; var4++) {
            var1.readBytes(this.data[var4].bytes);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBoolean(this.light);
        var1.writeVarInt(this.data.length);

        for (int var2 = 0; var2 < this.chunkX.length; var2++) {
            var1.writeInt(this.chunkX[var2]);
            var1.writeInt(this.chunkZ[var2]);
            var1.writeShort((short)(this.data[var2].sections & 65535));
        }

        for (int var3 = 0; var3 < this.chunkX.length; var3++) {
            var1.writeBytes(this.data[var3].bytes);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleWorldChunks(this);
    }

    @Environment(EnvType.CLIENT)
    public int getChunkX(int var1) {
        return this.chunkX[var1];
    }

    @Environment(EnvType.CLIENT)
    public int getChunkZ(int var1) {
        return this.chunkZ[var1];
    }

    @Environment(EnvType.CLIENT)
    public int getChunkCount() {
        return this.chunkX.length;
    }

    @Environment(EnvType.CLIENT)
    public byte[] getData(int var1) {
        return this.data[var1].bytes;
    }

    @Environment(EnvType.CLIENT)
    public int getSections(int var1) {
        return this.data[var1].sections;
    }
}

