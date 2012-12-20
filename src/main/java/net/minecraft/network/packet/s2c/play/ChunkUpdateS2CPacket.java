package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.class_673;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.ChunkSection;

public class ChunkUpdateS2CPacket extends Packet {
    public int field_2479;
    public int field_2480;
    public int field_2481;
    public int field_2482;
    private byte[] field_2484;
    private byte[] field_2485;
    public boolean field_2483;
    private int field_2486;
    private static byte[] field_2487 = new byte[196864];

    public ChunkUpdateS2CPacket() {
        this.affectsWorld = true;
    }

    public ChunkUpdateS2CPacket(Chunk var1, boolean var2, int var3) {
        this.affectsWorld = true;
        this.field_2479 = var1.chunkX;
        this.field_2480 = var1.chunkZ;
        this.field_2483 = var2;
        class_673 var4 = method_1813(var1, var2, var3);
        Deflater var5 = new Deflater(-1);
        this.field_2482 = var4.field_2490;
        this.field_2481 = var4.field_2489;

        try {
            this.field_2485 = var4.field_2488;
            var5.setInput(var4.field_2488, 0, var4.field_2488.length);
            var5.finish();
            this.field_2484 = new byte[var4.field_2488.length];
            this.field_2486 = var5.deflate(this.field_2484);
        } finally {
            var5.end();
        }
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.field_2479 = var1.readInt();
        this.field_2480 = var1.readInt();
        this.field_2483 = var1.readBoolean();
        this.field_2481 = var1.readShort();
        this.field_2482 = var1.readShort();
        this.field_2486 = var1.readInt();
        if (field_2487.length < this.field_2486) {
            field_2487 = new byte[this.field_2486];
        }

        var1.readFully(field_2487, 0, this.field_2486);
        int var2 = 0;

        for (int var3 = 0; var3 < 16; var3++) {
            var2 += this.field_2481 >> var3 & 1;
        }

        int var11 = 12288 * var2;
        if (this.field_2483) {
            var11 += 256;
        }

        this.field_2485 = new byte[var11];
        Inflater var4 = new Inflater();
        var4.setInput(field_2487, 0, this.field_2486);

        try {
            var4.inflate(this.field_2485);
        } catch (DataFormatException var9) {
            throw new IOException("Bad compressed data format");
        } finally {
            var4.end();
        }
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.field_2479);
        var1.writeInt(this.field_2480);
        var1.writeBoolean(this.field_2483);
        var1.writeShort((short)(this.field_2481 & 65535));
        var1.writeShort((short)(this.field_2482 & 65535));
        var1.writeInt(this.field_2486);
        var1.write(this.field_2484, 0, this.field_2486);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onChunkUpdate(this);
    }

    @Override
    public int getSize() {
        return 17 + this.field_2486;
    }

    @Environment(EnvType.CLIENT)
    public byte[] method_1814() {
        return this.field_2485;
    }

    public static class_673 method_1813(Chunk var0, boolean var1, int var2) {
        int var3 = 0;
        ChunkSection[] var4 = var0.getBlockStorage();
        int var5 = 0;
        class_673 var6 = new class_673();
        byte[] var7 = field_2487;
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
}

