package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.class_673;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;

public class ChunkDataS2CPacket implements Packet {
    private int chunkX;
    private int chunkZ;
    private class_673 field_11610;
    private boolean isFullChunk;

    public ChunkDataS2CPacket() {
    }

    public ChunkDataS2CPacket(Chunk var1, boolean var2, int var3) {
        this.chunkX = var1.chunkX;
        this.chunkZ = var1.chunkZ;
        this.isFullChunk = var2;
        this.field_11610 = method_10660(var1, var2, !var1.getWorld().dimension.hasNoSkylight(), var3);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.chunkX = var1.readInt();
        this.chunkZ = var1.readInt();
        this.isFullChunk = var1.readBoolean();
        this.field_11610 = new class_673();
        this.field_11610.field_2489 = var1.readShort();
        this.field_11610.field_2488 = var1.readByteArray();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.chunkX);
        var1.writeInt(this.chunkZ);
        var1.writeBoolean(this.isFullChunk);
        var1.writeShort((short)(this.field_11610.field_2489 & 65535));
        var1.writeByteArray(this.field_11610.field_2488);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onChunkData(this);
    }

    @Environment(EnvType.CLIENT)
    public byte[] method_7757() {
        return this.field_11610.field_2488;
    }

    protected static int method_10659(int var0, boolean var1, boolean var2) {
        int var3 = var0 * 2 * 16 * 16 * 16;
        int var4 = var0 * 16 * 16 * 16 / 2;
        int var5 = var1 ? var0 * 16 * 16 * 16 / 2 : 0;
        int var6 = var2 ? 256 : 0;
        return var3 + var4 + var5 + var6;
    }

    public static class_673 method_10660(Chunk var0, boolean var1, boolean var2, int var3) {
        ChunkSection[] var4 = var0.getBlockStorage();
        class_673 var5 = new class_673();
        ArrayList var6 = Lists.newArrayList();

        for (int var7 = 0; var7 < var4.length; var7++) {
            ChunkSection var8 = var4[var7];
            if (var8 != null && (!var1 || !var8.isEmpty()) && (var3 & 1 << var7) != 0) {
                var5.field_2489 |= 1 << var7;
                var6.add(var8);
            }
        }

        var5.field_2488 = new byte[method_10659(Integer.bitCount(var5.field_2489), var2, var1)];
        int var15 = 0;

        for (ChunkSection var9 : var6) {
            char[] var10 = var9.getBlockStates();

            for (char var14 : var10) {
                var5.field_2488[var15++] = (byte)(var14 & 0xFF);
                var5.field_2488[var15++] = (byte)(var14 >> '\b' & 0xFF);
            }
        }

        for (ChunkSection var20 : var6) {
            var15 = method_10661(var20.getBlockLight().getValue(), var5.field_2488, var15);
        }

        if (var2) {
            for (ChunkSection var21 : var6) {
                var15 = method_10661(var21.getSkyLight().getValue(), var5.field_2488, var15);
            }
        }

        if (var1) {
            method_10661(var0.getBiomeArray(), var5.field_2488, var15);
        }

        return var5;
    }

    private static int method_10661(byte[] var0, byte[] var1, int var2) {
        System.arraycopy(var0, 0, var1, var2, var0.length);
        return var2 + var0.length;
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
        return this.field_11610.field_2489;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldLoad() {
        return this.isFullChunk;
    }
}

