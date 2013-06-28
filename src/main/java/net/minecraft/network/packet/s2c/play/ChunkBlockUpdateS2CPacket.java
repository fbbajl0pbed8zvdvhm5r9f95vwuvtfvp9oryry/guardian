package net.minecraft.network.packet.s2c.play;

import java.io.ByteArrayOutputStream;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public class ChunkBlockUpdateS2CPacket extends Packet {
    public int x;
    public int z;
    public byte[] field_2412;
    public int field_2413;
    private static byte[] field_2414 = new byte[0];

    public ChunkBlockUpdateS2CPacket() {
        this.affectsWorld = true;
    }

    public ChunkBlockUpdateS2CPacket(int var1, int var2, short[] var3, int var4, World var5) {
        this.affectsWorld = true;
        this.x = var1;
        this.z = var2;
        this.field_2413 = var4;
        int var6 = 4 * var4;
        Chunk var7 = var5.getChunk(var1, var2);

        try {
            if (var4 >= 64) {
                this.logger.info("ChunkTilesUpdatePacket compress " + var4);
                if (field_2414.length < var6) {
                    field_2414 = new byte[var6];
                }
            } else {
                ByteArrayOutputStream var8 = new ByteArrayOutputStream(var6);
                DataOutputStream var9 = new DataOutputStream(var8);

                for (int var10 = 0; var10 < var4; var10++) {
                    int var11 = var3[var10] >> 12 & 15;
                    int var12 = var3[var10] >> 8 & 15;
                    int var13 = var3[var10] & 255;
                    var9.writeShort(var3[var10]);
                    var9.writeShort((short)((var7.getBlock(var11, var13, var12) & 4095) << 4 | var7.getBlockData(var11, var13, var12) & 15));
                }

                this.field_2412 = var8.toByteArray();
                if (this.field_2412.length != var6) {
                    throw new RuntimeException("Expected length " + var6 + " doesn't match received length " + this.field_2412.length);
                }
            }
        } catch (IOException var14) {
            this.logger.severe("Couldn't create chunk packet", var14);
            this.field_2412 = null;
        }
    }

    @Override
    public void read(DataInput var1) {
        this.x = var1.readInt();
        this.z = var1.readInt();
        this.field_2413 = var1.readShort() & '\uffff';
        int var2 = var1.readInt();
        if (var2 > 0) {
            this.field_2412 = new byte[var2];
            var1.readFully(this.field_2412);
        }
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.x);
        var1.writeInt(this.z);
        var1.writeShort((short)this.field_2413);
        if (this.field_2412 != null) {
            var1.writeInt(this.field_2412.length);
            var1.write(this.field_2412);
        } else {
            var1.writeInt(0);
        }
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onChunkBlockUpdate(this);
    }

    @Override
    public int getSize() {
        return 10 + this.field_2413 * 4;
    }
}

