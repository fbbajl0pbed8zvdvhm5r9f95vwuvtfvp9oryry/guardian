package net.minecraft.network.packet.s2c.play;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkDeltaUpdateS2CPacket extends Packet {
    private static final Logger field_8596 = LogManager.getLogger();
    private ChunkPos pos;
    private byte[] field_8598;
    private int field_8599;

    public ChunkDeltaUpdateS2CPacket() {
    }

    public ChunkDeltaUpdateS2CPacket(int var1, short[] var2, Chunk var3) {
        this.pos = new ChunkPos(var3.chunkX, var3.chunkZ);
        this.field_8599 = var1;
        int var4 = 4 * var1;

        try {
            ByteArrayOutputStream var5 = new ByteArrayOutputStream(var4);
            DataOutputStream var6 = new DataOutputStream(var5);

            for (int var7 = 0; var7 < var1; var7++) {
                int var8 = var2[var7] >> 12 & 15;
                int var9 = var2[var7] >> 8 & 15;
                int var10 = var2[var7] & 255;
                var6.writeShort(var2[var7]);
                var6.writeShort((short)((Block.getIdByBlock(var3.getBlock(var8, var10, var9)) & 4095) << 4 | var3.getBlockData(var8, var10, var9) & 15));
            }

            this.field_8598 = var5.toByteArray();
            if (this.field_8598.length != var4) {
                throw new RuntimeException("Expected length " + var4 + " doesn't match received length " + this.field_8598.length);
            }
        } catch (IOException var11) {
            field_8596.error("Couldn't create bulk block update packet", var11);
            this.field_8598 = null;
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = new ChunkPos(var1.readInt(), var1.readInt());
        this.field_8599 = var1.readShort() & '\uffff';
        int var2 = var1.readInt();
        if (var2 > 0) {
            this.field_8598 = new byte[var2];
            var1.readBytes(this.field_8598);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.pos.x);
        var1.writeInt(this.pos.z);
        var1.writeShort((short)this.field_8599);
        if (this.field_8598 != null) {
            var1.writeInt(this.field_8598.length);
            var1.writeBytes(this.field_8598);
        } else {
            var1.writeInt(0);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onChunkDeltaUpdate(this);
    }

    @Override
    public String dataToString() {
        return String.format("xc=%d, zc=%d, count=%d", this.pos.x, this.pos.z, this.field_8599);
    }

    @Environment(EnvType.CLIENT)
    public ChunkPos method_7706() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public byte[] method_7707() {
        return this.field_8598;
    }

    @Environment(EnvType.CLIENT)
    public int method_7708() {
        return this.field_8599;
    }
}

