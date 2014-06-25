package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;

public class WorldChunkS2CPacket implements Packet {
    private int chunkX;
    private int chunkZ;
    private int sectionsWithData;
    private byte[] compressedData;
    private byte[] data;
    private boolean full;
    private int compressedSize;
    private static byte[] buffer = new byte[196864];

    public WorldChunkS2CPacket() {
    }

    public WorldChunkS2CPacket(WorldChunk var1, boolean var2, int var3) {
        this.chunkX = var1.chunkX;
        this.chunkZ = var1.chunkZ;
        this.full = var2;
        WorldChunkS2CPacket__ChunkData var4 = writeChunkData(var1, var2, var3);
        Deflater var5 = new Deflater(-1);
        this.sectionsWithData = var4.sections;

        try {
            this.data = var4.bytes;
            var5.setInput(var4.bytes, 0, var4.bytes.length);
            var5.finish();
            this.compressedData = new byte[var4.bytes.length];
            this.compressedSize = var5.deflate(this.compressedData);
        } finally {
            var5.end();
        }
    }

    public static int getFullChunkDataSize() {
        return 196864;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.chunkX = var1.readInt();
        this.chunkZ = var1.readInt();
        this.full = var1.readBoolean();
        this.sectionsWithData = var1.readShort();
        this.compressedSize = var1.readInt();
        if (buffer.length < this.compressedSize) {
            buffer = new byte[this.compressedSize];
        }

        var1.readBytes(buffer, 0, this.compressedSize);
        int var2 = 0;

        for (int var3 = 0; var3 < 16; var3++) {
            var2 += this.sectionsWithData >> var3 & 1;
        }

        int var15 = var2 * 8192;
        int var4 = var2 * 4096 / 2;
        int var5 = var2 * 4096 / 2;
        short var6 = 256;
        int var7 = var15 + var4 + var5 + var6;
        this.data = new byte[var7];
        Inflater var8 = new Inflater();
        var8.setInput(buffer, 0, this.compressedSize);

        try {
            var8.inflate(this.data);
        } catch (DataFormatException var13) {
            throw new IOException("Bad compressed data format");
        } finally {
            var8.end();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.chunkX);
        var1.writeInt(this.chunkZ);
        var1.writeBoolean(this.full);
        var1.writeShort((short)(this.sectionsWithData & 65535));
        var1.writeInt(this.compressedSize);
        var1.writeBytes(this.compressedData, 0, this.compressedSize);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleWorldChunk(this);
    }

    @Environment(EnvType.CLIENT)
    public byte[] getChunkData() {
        return this.data;
    }

    public static WorldChunkS2CPacket__ChunkData writeChunkData(WorldChunk var0, boolean var1, int var2) {
        int var3 = 0;
        WorldChunkSection[] var4 = var0.getSections();
        WorldChunkS2CPacket__ChunkData var5 = new WorldChunkS2CPacket__ChunkData();
        byte[] var6 = buffer;

        for (int var7 = 0; var7 < var4.length; var7++) {
            if (var4[var7] != null && (!var1 || !var4[var7].isEmpty()) && (var2 & 1 << var7) != 0) {
                var5.sections |= 1 << var7;
            }
        }

        for (int var14 = 0; var14 < var4.length; var14++) {
            if (var4[var14] != null && (!var1 || !var4[var14].isEmpty()) && (var2 & 1 << var14) != 0) {
                char[] var8 = var4[var14].getBlockStates();

                for (char var12 : var8) {
                    var6[var3++] = (byte)(var12 & 0xFF);
                    var6[var3++] = (byte)(var12 >> '\b' & 0xFF);
                }
            }
        }

        for (int var15 = 0; var15 < var4.length; var15++) {
            if (var4[var15] != null && (!var1 || !var4[var15].isEmpty()) && (var2 & 1 << var15) != 0) {
                ChunkNibbleStorage var18 = var4[var15].getBlockLightStorage();
                System.arraycopy(var18.getData(), 0, var6, var3, var18.getData().length);
                var3 += var18.getData().length;
            }
        }

        if (!var0.getWorld().dimension.hasNoSky()) {
            for (int var16 = 0; var16 < var4.length; var16++) {
                if (var4[var16] != null && (!var1 || !var4[var16].isEmpty()) && (var2 & 1 << var16) != 0) {
                    ChunkNibbleStorage var19 = var4[var16].getSkyLightStorage();
                    System.arraycopy(var19.getData(), 0, var6, var3, var19.getData().length);
                    var3 += var19.getData().length;
                }
            }
        }

        if (var1) {
            byte[] var17 = var0.getBiomes();
            System.arraycopy(var17, 0, var6, var3, var17.length);
            var3 += var17.length;
        }

        var5.bytes = new byte[var3];
        System.arraycopy(var6, 0, var5.bytes, 0, var3);
        return var5;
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
        return this.sectionsWithData;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFull() {
        return this.full;
    }
}

