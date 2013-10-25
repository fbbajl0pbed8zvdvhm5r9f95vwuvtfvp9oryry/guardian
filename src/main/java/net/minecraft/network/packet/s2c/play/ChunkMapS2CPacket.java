package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.List;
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

public class ChunkMapS2CPacket extends Packet {
    private int[] xPositions;
    private int[] zPositions;
    private int[] field_8644;
    private int[] field_8645;
    private byte[] field_8646;
    private byte[][] field_8647;
    private int field_8648;
    private boolean notNether;
    private static byte[] field_8650 = new byte[0];

    public ChunkMapS2CPacket() {
    }

    public ChunkMapS2CPacket(List var1) {
        int var2 = var1.size();
        this.xPositions = new int[var2];
        this.zPositions = new int[var2];
        this.field_8644 = new int[var2];
        this.field_8645 = new int[var2];
        this.field_8647 = new byte[var2][];
        this.notNether = !var1.isEmpty() && !((Chunk)var1.get(0)).world.dimension.hasNoSkylight;
        int var3 = 0;

        for (int var4 = 0; var4 < var2; var4++) {
            Chunk var5 = (Chunk)var1.get(var4);
            class_673 var6 = ChunkDataS2CPacket.method_7754(var5, true, 65535);
            if (field_8650.length < var3 + var6.field_2488.length) {
                byte[] var7 = new byte[var3 + var6.field_2488.length];
                System.arraycopy(field_8650, 0, var7, 0, field_8650.length);
                field_8650 = var7;
            }

            System.arraycopy(var6.field_2488, 0, field_8650, var3, var6.field_2488.length);
            var3 += var6.field_2488.length;
            this.xPositions[var4] = var5.chunkX;
            this.zPositions[var4] = var5.chunkZ;
            this.field_8644[var4] = var6.field_2489;
            this.field_8645[var4] = var6.field_2490;
            this.field_8647[var4] = var6.field_2488;
        }

        Deflater var11 = new Deflater(-1);

        try {
            var11.setInput(field_8650, 0, var3);
            var11.finish();
            this.field_8646 = new byte[var3];
            this.field_8648 = var11.deflate(this.field_8646);
        } finally {
            var11.end();
        }
    }

    public static int method_7766() {
        return 5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        short var2 = var1.readShort();
        this.field_8648 = var1.readInt();
        this.notNether = var1.readBoolean();
        this.xPositions = new int[var2];
        this.zPositions = new int[var2];
        this.field_8644 = new int[var2];
        this.field_8645 = new int[var2];
        this.field_8647 = new byte[var2][];
        if (field_8650.length < this.field_8648) {
            field_8650 = new byte[this.field_8648];
        }

        var1.readBytes(field_8650, 0, this.field_8648);
        byte[] var3 = new byte[ChunkDataS2CPacket.method_7756() * var2];
        Inflater var4 = new Inflater();
        var4.setInput(field_8650, 0, this.field_8648);

        try {
            var4.inflate(var3);
        } catch (DataFormatException var12) {
            throw new IOException("Bad compressed data format");
        } finally {
            var4.end();
        }

        int var5 = 0;

        for (int var6 = 0; var6 < var2; var6++) {
            this.xPositions[var6] = var1.readInt();
            this.zPositions[var6] = var1.readInt();
            this.field_8644[var6] = var1.readShort();
            this.field_8645[var6] = var1.readShort();
            int var7 = 0;
            int var8 = 0;

            for (int var9 = 0; var9 < 16; var9++) {
                var7 += this.field_8644[var6] >> var9 & 1;
                var8 += this.field_8645[var6] >> var9 & 1;
            }

            int var14 = 2048 * 4 * var7 + 256;
            var14 += 2048 * var8;
            if (this.notNether) {
                var14 += 2048 * var7;
            }

            this.field_8647[var6] = new byte[var14];
            System.arraycopy(var3, var5, this.field_8647[var6], 0, var14);
            var5 += var14;
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeShort(this.xPositions.length);
        var1.writeInt(this.field_8648);
        var1.writeBoolean(this.notNether);
        var1.writeBytes(this.field_8646, 0, this.field_8648);

        for (int var2 = 0; var2 < this.xPositions.length; var2++) {
            var1.writeInt(this.xPositions[var2]);
            var1.writeInt(this.zPositions[var2]);
            var1.writeShort((short)(this.field_8644[var2] & 65535));
            var1.writeShort((short)(this.field_8645[var2] & 65535));
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onChunkMap(this);
    }

    @Environment(EnvType.CLIENT)
    public int getXPos(int var1) {
        return this.xPositions[var1];
    }

    @Environment(EnvType.CLIENT)
    public int getZPos(int var1) {
        return this.zPositions[var1];
    }

    @Environment(EnvType.CLIENT)
    public int getXPosLength() {
        return this.xPositions.length;
    }

    @Environment(EnvType.CLIENT)
    public byte[] getDataBytes(int var1) {
        return this.field_8647[var1];
    }

    @Override
    public String dataToString() {
        StringBuilder var1 = new StringBuilder();

        for (int var2 = 0; var2 < this.xPositions.length; var2++) {
            if (var2 > 0) {
                var1.append(", ");
            }

            var1.append(
                String.format(
                    "{x=%d, z=%d, sections=%d, adds=%d, data=%d}",
                    this.xPositions[var2],
                    this.zPositions[var2],
                    this.field_8644[var2],
                    this.field_8645[var2],
                    this.field_8647[var2].length
                )
            );
        }

        return String.format("size=%d, chunks=%d[%s]", this.field_8648, this.xPositions.length, var1);
    }

    @Environment(EnvType.CLIENT)
    public int[] method_7769() {
        return this.field_8644;
    }

    @Environment(EnvType.CLIENT)
    public int[] method_7770() {
        return this.field_8645;
    }
}

