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

public class WorldChunkS2CPacket extends Packet {
    private int chunkX;
    private int chunkZ;
    private int sectionsWithData;
    private int sectionsWithBlockIdsUpper;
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
        this.sectionsWithBlockIdsUpper = var4.sectionsWithBlockIdsUpper;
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
        this.sectionsWithBlockIdsUpper = var1.readShort();
        this.compressedSize = var1.readInt();
        if (buffer.length < this.compressedSize) {
            buffer = new byte[this.compressedSize];
        }

        var1.readBytes(buffer, 0, this.compressedSize);
        int var2 = 0;

        for (int var3 = 0; var3 < 16; var3++) {
            var2 += this.sectionsWithData >> var3 & 1;
        }

        int var11 = 12288 * var2;
        if (this.full) {
            var11 += 256;
        }

        this.data = new byte[var11];
        Inflater var4 = new Inflater();
        var4.setInput(buffer, 0, this.compressedSize);

        try {
            var4.inflate(this.data);
        } catch (DataFormatException var9) {
            throw new IOException("Bad compressed data format");
        } finally {
            var4.end();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.chunkX);
        var1.writeInt(this.chunkZ);
        var1.writeBoolean(this.full);
        var1.writeShort((short)(this.sectionsWithData & 65535));
        var1.writeShort((short)(this.sectionsWithBlockIdsUpper & 65535));
        var1.writeInt(this.compressedSize);
        var1.writeBytes(this.compressedData, 0, this.compressedSize);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleWorldChunk(this);
    }

    @Override
    public String asString() {
        return String.format(
            "x=%d, z=%d, full=%b, sects=%d, add=%d, size=%d",
            this.chunkX,
            this.chunkZ,
            this.full,
            this.sectionsWithData,
            this.sectionsWithBlockIdsUpper,
            this.compressedSize
        );
    }

    @Environment(EnvType.CLIENT)
    public byte[] getChunkData() {
        return this.data;
    }

    public static WorldChunkS2CPacket__ChunkData writeChunkData(WorldChunk var0, boolean var1, int var2) {
        int var3 = 0;
        WorldChunkSection[] var4 = var0.getSections();
        int var5 = 0;
        WorldChunkS2CPacket__ChunkData var6 = new WorldChunkS2CPacket__ChunkData();
        byte[] var7 = buffer;

        for (int var8 = 0; var8 < var4.length; var8++) {
            if (var4[var8] != null && (!var1 || !var4[var8].isEmpty()) && (var2 & 1 << var8) != 0) {
                var6.sections |= 1 << var8;
                if (var4[var8].getBlockIdsUpperStorage() != null) {
                    var6.sectionsWithBlockIdsUpper |= 1 << var8;
                    var5++;
                }
            }
        }

        for (int var10 = 0; var10 < var4.length; var10++) {
            if (var4[var10] != null && (!var1 || !var4[var10].isEmpty()) && (var2 & 1 << var10) != 0) {
                byte[] var9 = var4[var10].getBlockIdsLower();
                System.arraycopy(var9, 0, var7, var3, var9.length);
                var3 += var9.length;
            }
        }

        for (int var11 = 0; var11 < var4.length; var11++) {
            if (var4[var11] != null && (!var1 || !var4[var11].isEmpty()) && (var2 & 1 << var11) != 0) {
                ChunkNibbleStorage var16 = var4[var11].getBlockMetadataStorage();
                System.arraycopy(var16.getData(), 0, var7, var3, var16.getData().length);
                var3 += var16.getData().length;
            }
        }

        for (int var12 = 0; var12 < var4.length; var12++) {
            if (var4[var12] != null && (!var1 || !var4[var12].isEmpty()) && (var2 & 1 << var12) != 0) {
                ChunkNibbleStorage var17 = var4[var12].getBlockLightStorage();
                System.arraycopy(var17.getData(), 0, var7, var3, var17.getData().length);
                var3 += var17.getData().length;
            }
        }

        if (!var0.getWorld().dimension.hasNoSky()) {
            for (int var13 = 0; var13 < var4.length; var13++) {
                if (var4[var13] != null && (!var1 || !var4[var13].isEmpty()) && (var2 & 1 << var13) != 0) {
                    ChunkNibbleStorage var18 = var4[var13].getSkyLightStorage();
                    System.arraycopy(var18.getData(), 0, var7, var3, var18.getData().length);
                    var3 += var18.getData().length;
                }
            }
        }

        if (var5 > 0) {
            for (int var14 = 0; var14 < var4.length; var14++) {
                if (var4[var14] != null && (!var1 || !var4[var14].isEmpty()) && var4[var14].getBlockIdsUpperStorage() != null && (var2 & 1 << var14) != 0) {
                    ChunkNibbleStorage var19 = var4[var14].getBlockIdsUpperStorage();
                    System.arraycopy(var19.getData(), 0, var7, var3, var19.getData().length);
                    var3 += var19.getData().length;
                }
            }
        }

        if (var1) {
            byte[] var15 = var0.getBiomes();
            System.arraycopy(var15, 0, var7, var3, var15.length);
            var3 += var15.length;
        }

        var6.bytes = new byte[var3];
        System.arraycopy(var7, 0, var6.bytes, 0, var3);
        return var6;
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
    public int getSectionsWithBlockIdsUpper() {
        return this.sectionsWithBlockIdsUpper;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFull() {
        return this.full;
    }
}

