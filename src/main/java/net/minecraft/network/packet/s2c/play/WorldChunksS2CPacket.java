package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.chunk.WorldChunk;

public class WorldChunksS2CPacket implements Packet {
    private int[] chunkX;
    private int[] chunkZ;
    private int[] sections;
    private byte[] compressedData;
    private byte[][] data;
    private int size;
    private boolean light;
    private static byte[] buffer = new byte[0];

    public WorldChunksS2CPacket() {
    }

    public WorldChunksS2CPacket(List var1) {
        int var2 = var1.size();
        this.chunkX = new int[var2];
        this.chunkZ = new int[var2];
        this.sections = new int[var2];
        this.data = new byte[var2][];
        this.light = !var1.isEmpty() && !((WorldChunk)var1.get(0)).getWorld().dimension.hasNoSky();
        int var3 = 0;

        for (int var4 = 0; var4 < var2; var4++) {
            WorldChunk var5 = (WorldChunk)var1.get(var4);
            WorldChunkS2CPacket__ChunkData var6 = WorldChunkS2CPacket.writeChunkData(var5, true, 65535);
            if (buffer.length < var3 + var6.bytes.length) {
                byte[] var7 = new byte[var3 + var6.bytes.length];
                System.arraycopy(buffer, 0, var7, 0, buffer.length);
                buffer = var7;
            }

            System.arraycopy(var6.bytes, 0, buffer, var3, var6.bytes.length);
            var3 += var6.bytes.length;
            this.chunkX[var4] = var5.chunkX;
            this.chunkZ[var4] = var5.chunkZ;
            this.sections[var4] = var6.sections;
            this.data[var4] = var6.bytes;
        }

        Deflater var11 = new Deflater(-1);

        try {
            var11.setInput(buffer, 0, var3);
            var11.finish();
            this.compressedData = new byte[var3];
            this.size = var11.deflate(this.compressedData);
        } finally {
            var11.end();
        }
    }

    public static int getPlayerChunkUpdateLimit() {
        return 5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        short var2 = var1.readShort();
        this.size = var1.readInt();
        this.light = var1.readBoolean();
        this.chunkX = new int[var2];
        this.chunkZ = new int[var2];
        this.sections = new int[var2];
        this.data = new byte[var2][];
        if (buffer.length < this.size) {
            buffer = new byte[this.size];
        }

        var1.readBytes(buffer, 0, this.size);
        byte[] var3 = new byte[WorldChunkS2CPacket.getFullChunkDataSize() * var2];
        Inflater var4 = new Inflater();
        var4.setInput(buffer, 0, this.size);

        try {
            var4.inflate(var3);
        } catch (DataFormatException var15) {
            throw new IOException("Bad compressed data format");
        } finally {
            var4.end();
        }

        int var5 = 0;

        for (int var6 = 0; var6 < var2; var6++) {
            this.chunkX[var6] = var1.readInt();
            this.chunkZ[var6] = var1.readInt();
            this.sections[var6] = var1.readShort();
            int var7 = 0;

            for (int var8 = 0; var8 < 16; var8++) {
                var7 += this.sections[var6] >> var8 & 1;
            }

            int var17 = var7 * 8192;
            int var9 = var7 * 4096 / 2;
            int var10 = this.light ? var7 * 4096 / 2 : 0;
            short var11 = 256;
            int var12 = var17 + var9 + var10 + var11;
            this.data[var6] = new byte[var12];
            System.arraycopy(var3, var5, this.data[var6], 0, var12);
            var5 += var12;
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeShort(this.chunkX.length);
        var1.writeInt(this.size);
        var1.writeBoolean(this.light);
        var1.writeBytes(this.compressedData, 0, this.size);

        for (int var2 = 0; var2 < this.chunkX.length; var2++) {
            var1.writeInt(this.chunkX[var2]);
            var1.writeInt(this.chunkZ[var2]);
            var1.writeShort((short)(this.sections[var2] & 65535));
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
        return this.data[var1];
    }

    @Environment(EnvType.CLIENT)
    public int[] getSections() {
        return this.sections;
    }
}

