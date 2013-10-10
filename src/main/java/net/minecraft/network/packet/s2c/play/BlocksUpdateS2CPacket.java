package net.minecraft.network.packet.s2c.play;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BlocksUpdateS2CPacket extends Packet {
    private static final Logger LOGGER = LogManager.getLogger();
    public int chunkX;
    public int chunkZ;
    public byte[] updates;
    public int blockChangeCount;
    private static byte[] buffer = new byte[0];

    public BlocksUpdateS2CPacket() {
    }

    public BlocksUpdateS2CPacket(int var1, int var2, short[] var3, int var4, World var5) {
        this.chunkX = var1;
        this.chunkZ = var2;
        this.blockChangeCount = var4;
        int var6 = 4 * var4;
        WorldChunk var7 = var5.getChunkAt(var1, var2);

        try {
            if (var4 >= 64) {
                LOGGER.info("ChunkBlockUpdatePacket compress " + var4);
                if (buffer.length < var6) {
                    buffer = new byte[var6];
                }
            } else {
                ByteArrayOutputStream var8 = new ByteArrayOutputStream(var6);
                DataOutputStream var9 = new DataOutputStream(var8);

                for (int var10 = 0; var10 < var4; var10++) {
                    int var11 = var3[var10] >> 12 & 15;
                    int var12 = var3[var10] >> 8 & 15;
                    int var13 = var3[var10] & 255;
                    var9.writeShort(var3[var10]);
                    var9.writeShort(
                        (short)((Block.getId(var7.getBlockAt(var11, var13, var12)) & 4095) << 4 | var7.getBlockMetadataAt(var11, var13, var12) & 15)
                    );
                }

                this.updates = var8.toByteArray();
                if (this.updates.length != var6) {
                    throw new RuntimeException("Expected length " + var6 + " doesn't match received length " + this.updates.length);
                }
            }
        } catch (IOException var14) {
            LOGGER.error("Couldn't create chunk packet", var14);
            this.updates = null;
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.chunkX = var1.readInt();
        this.chunkZ = var1.readInt();
        this.blockChangeCount = var1.readShort() & '\uffff';
        int var2 = var1.readInt();
        if (var2 > 0) {
            this.updates = new byte[var2];
            var1.readBytes(this.updates);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.chunkX);
        var1.writeInt(this.chunkZ);
        var1.writeShort((short)this.blockChangeCount);
        if (this.updates != null) {
            var1.writeInt(this.updates.length);
            var1.writeBytes(this.updates);
        } else {
            var1.writeInt(0);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleBlocksUpdate(this);
    }

    @Override
    public String asString() {
        return String.format("xc=%d, zc=%d, count=%d", this.chunkX, this.chunkZ, this.blockChangeCount);
    }
}

