package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.class_673;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.world.chunk.Chunk;

public class class_687 extends Packet {
    private int[] field_2532;
    private int[] field_2533;
    public int[] field_2530;
    public int[] field_2531;
    private byte[] field_2534;
    private byte[][] field_2535;
    private int field_2536;
    private static byte[] field_2537 = new byte[0];

    public class_687() {
    }

    public class_687(List var1) {
        int var2 = var1.size();
        this.field_2532 = new int[var2];
        this.field_2533 = new int[var2];
        this.field_2530 = new int[var2];
        this.field_2531 = new int[var2];
        this.field_2535 = new byte[var2][];
        int var3 = 0;

        for (int var4 = 0; var4 < var2; var4++) {
            Chunk var5 = (Chunk)var1.get(var4);
            class_673 var6 = ChunkUpdateS2CPacket.method_1813(var5, true, 65535);
            if (field_2537.length < var3 + var6.field_2488.length) {
                byte[] var7 = new byte[var3 + var6.field_2488.length];
                System.arraycopy(field_2537, 0, var7, 0, field_2537.length);
                field_2537 = var7;
            }

            System.arraycopy(var6.field_2488, 0, field_2537, var3, var6.field_2488.length);
            var3 += var6.field_2488.length;
            this.field_2532[var4] = var5.chunkX;
            this.field_2533[var4] = var5.chunkZ;
            this.field_2530[var4] = var6.field_2489;
            this.field_2531[var4] = var6.field_2490;
            this.field_2535[var4] = var6.field_2488;
        }

        Deflater var11 = new Deflater(-1);

        try {
            var11.setInput(field_2537, 0, var3);
            var11.finish();
            this.field_2534 = new byte[var3];
            this.field_2536 = var11.deflate(this.field_2534);
        } finally {
            var11.end();
        }
    }

    @Override
    public void readFrom(DataInputStream var1) {
        short var2 = var1.readShort();
        this.field_2536 = var1.readInt();
        this.field_2532 = new int[var2];
        this.field_2533 = new int[var2];
        this.field_2530 = new int[var2];
        this.field_2531 = new int[var2];
        this.field_2535 = new byte[var2][];
        if (field_2537.length < this.field_2536) {
            field_2537 = new byte[this.field_2536];
        }

        var1.readFully(field_2537, 0, this.field_2536);
        byte[] var3 = new byte[196864 * var2];
        Inflater var4 = new Inflater();
        var4.setInput(field_2537, 0, this.field_2536);

        try {
            var4.inflate(var3);
        } catch (DataFormatException var11) {
            throw new IOException("Bad compressed data format");
        } finally {
            var4.end();
        }

        int var5 = 0;

        for (int var6 = 0; var6 < var2; var6++) {
            this.field_2532[var6] = var1.readInt();
            this.field_2533[var6] = var1.readInt();
            this.field_2530[var6] = var1.readShort();
            this.field_2531[var6] = var1.readShort();
            int var7 = 0;

            for (int var8 = 0; var8 < 16; var8++) {
                var7 += this.field_2530[var6] >> var8 & 1;
            }

            int var13 = 2048 * 5 * var7 + 256;
            this.field_2535[var6] = new byte[var13];
            System.arraycopy(var3, var5, this.field_2535[var6], 0, var13);
            var5 += var13;
        }
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeShort(this.field_2532.length);
        var1.writeInt(this.field_2536);
        var1.write(this.field_2534, 0, this.field_2536);

        for (int var2 = 0; var2 < this.field_2532.length; var2++) {
            var1.writeInt(this.field_2532[var2]);
            var1.writeInt(this.field_2533[var2]);
            var1.writeShort((short)(this.field_2530[var2] & 65535));
            var1.writeShort((short)(this.field_2531[var2] & 65535));
        }
    }

    @Override
    public void apply(PacketListener var1) {
        var1.method_1881(this);
    }

    @Override
    public int getSize() {
        return 6 + this.field_2536 + 12 * this.method_1818();
    }

    @Environment(EnvType.CLIENT)
    public int method_1815(int var1) {
        return this.field_2532[var1];
    }

    @Environment(EnvType.CLIENT)
    public int method_1816(int var1) {
        return this.field_2533[var1];
    }

    public int method_1818() {
        return this.field_2532.length;
    }

    @Override
    public boolean canApplyAsync() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public byte[] method_1817(int var1) {
        return this.field_2535[var1];
    }
}

