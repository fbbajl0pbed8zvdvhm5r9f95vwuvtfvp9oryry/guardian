package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.class_673;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.ChunkSection;

public class ChunkDataS2CPacket extends Packet {
    private int chunkX;
    private int chunkZ;
    private int sections;
    private int field_8636;
    private byte[] field_8637;
    private byte[] field_8638;
    private boolean isFullChunk;
    private int field_8640;
    private static byte[] field_8641 = new byte[196864];

    public ChunkDataS2CPacket() {
    }

    public ChunkDataS2CPacket(Chunk var1, boolean var2, int var3) {
        this.chunkX = var1.chunkX;
        this.chunkZ = var1.chunkZ;
        this.isFullChunk = var2;
        class_673 var4 = method_7754(var1, var2, var3);
        Deflater var5 = new Deflater(-1);
        this.field_8636 = var4.field_2490;
        this.sections = var4.field_2489;

        try {
            this.field_8638 = var4.field_2488;
            var5.setInput(var4.field_2488, 0, var4.field_2488.length);
            var5.finish();
            this.field_8637 = new byte[var4.field_2488.length];
            this.field_8640 = var5.deflate(this.field_8637);
        } finally {
            var5.end();
        }
    }

    public static int method_7756() {
        return 196864;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.chunkX = var1.readInt();
        this.chunkZ = var1.readInt();
        this.isFullChunk = var1.readBoolean();
        this.sections = var1.readShort();
        this.field_8636 = var1.readShort();
        this.field_8640 = var1.readInt();
        if (field_8641.length < this.field_8640) {
            field_8641 = new byte[this.field_8640];
        }

        var1.readBytes(field_8641, 0, this.field_8640);
        int var2 = 0;

        for (int var3 = 0; var3 < 16; var3++) {
            var2 += this.sections >> var3 & 1;
        }

        int var11 = 12288 * var2;
        if (this.isFullChunk) {
            var11 += 256;
        }

        this.field_8638 = new byte[var11];
        Inflater var4 = new Inflater();
        var4.setInput(field_8641, 0, this.field_8640);

        try {
            var4.inflate(this.field_8638);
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
        var1.writeBoolean(this.isFullChunk);
        var1.writeShort((short)(this.sections & 65535));
        var1.writeShort((short)(this.field_8636 & 65535));
        var1.writeInt(this.field_8640);
        var1.writeBytes(this.field_8637, 0, this.field_8640);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onChunkData(this);
    }

    @Override
    public String dataToString() {
        return String.format(
            "x=%d, z=%d, full=%b, sects=%d, add=%d, size=%d", this.chunkX, this.chunkZ, this.isFullChunk, this.sections, this.field_8636, this.field_8640
        );
    }

    @Environment(EnvType.CLIENT)
    public byte[] method_7757() {
        return this.field_8638;
    }

    public static class_673 method_7754(Chunk var0, boolean var1, int var2) {
        int var3 = 0;
        ChunkSection[] var4 = var0.getBlockStorage();
        int var5 = 0;
        class_673 var6 = new class_673();
        byte[] var7 = field_8641;
        if (var1) {
            var0.field_4738 = true;
        }

        for (int var8 = 0; var8 < var4.length; var8++) {
            if (var4[var8] != null && (!var1 || !var4[var8].isEmpty()) && (var2 & 1 << var8) != 0) {
                var6.field_2489 |= 1 << var8;
                if (var4[var8].method_3944() != null) {
                    var6.field_2490 |= 1 << var8;
                    var5++;
                }
            }
        }

        for (int var10 = 0; var10 < var4.length; var10++) {
            if (var4[var10] != null && (!var1 || !var4[var10].isEmpty()) && (var2 & 1 << var10) != 0) {
                byte[] var9 = var4[var10].getBlocks();
                System.arraycopy(var9, 0, var7, var3, var9.length);
                var3 += var9.length;
            }
        }

        for (int var11 = 0; var11 < var4.length; var11++) {
            if (var4[var11] != null && (!var1 || !var4[var11].isEmpty()) && (var2 & 1 << var11) != 0) {
                ChunkNibbleArray var16 = var4[var11].getBlockData();
                System.arraycopy(var16.bytes, 0, var7, var3, var16.bytes.length);
                var3 += var16.bytes.length;
            }
        }

        for (int var12 = 0; var12 < var4.length; var12++) {
            if (var4[var12] != null && (!var1 || !var4[var12].isEmpty()) && (var2 & 1 << var12) != 0) {
                ChunkNibbleArray var17 = var4[var12].getBlockLight();
                System.arraycopy(var17.bytes, 0, var7, var3, var17.bytes.length);
                var3 += var17.bytes.length;
            }
        }

        if (!var0.world.dimension.hasNoSkylight) {
            for (int var13 = 0; var13 < var4.length; var13++) {
                if (var4[var13] != null && (!var1 || !var4[var13].isEmpty()) && (var2 & 1 << var13) != 0) {
                    ChunkNibbleArray var18 = var4[var13].getSkyLight();
                    System.arraycopy(var18.bytes, 0, var7, var3, var18.bytes.length);
                    var3 += var18.bytes.length;
                }
            }
        }

        if (var5 > 0) {
            for (int var14 = 0; var14 < var4.length; var14++) {
                if (var4[var14] != null && (!var1 || !var4[var14].isEmpty()) && var4[var14].method_3944() != null && (var2 & 1 << var14) != 0) {
                    ChunkNibbleArray var19 = var4[var14].method_3944();
                    System.arraycopy(var19.bytes, 0, var7, var3, var19.bytes.length);
                    var3 += var19.bytes.length;
                }
            }
        }

        if (var1) {
            byte[] var15 = var0.getBiomeArray();
            System.arraycopy(var15, 0, var7, var3, var15.length);
            var3 += var15.length;
        }

        var6.field_2488 = new byte[var3];
        System.arraycopy(var7, 0, var6.field_2488, 0, var3);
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
    public int method_7760() {
        return this.sections;
    }

    @Environment(EnvType.CLIENT)
    public int method_7761() {
        return this.field_8636;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldLoad() {
        return this.isFullChunk;
    }
}

