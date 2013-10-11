package net.minecraft.network.packet.s2c.play;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BlocksUpdateS2CPacket extends Packet {
    private static final Logger LOGGER = LogManager.getLogger();
    private ChunkPos chunkPos;
    private byte[] updates;
    private int blockChangeCount;

    public BlocksUpdateS2CPacket() {
    }

    public BlocksUpdateS2CPacket(int var1, short[] var2, WorldChunk var3) {
        this.chunkPos = new ChunkPos(var3.chunkX, var3.chunkZ);
        this.blockChangeCount = var1;
        int var4 = 4 * var1;

        try {
            ByteArrayOutputStream var5 = new ByteArrayOutputStream(var4);
            DataOutputStream var6 = new DataOutputStream(var5);

            for (int var7 = 0; var7 < var1; var7++) {
                int var8 = var2[var7] >> 12 & 15;
                int var9 = var2[var7] >> 8 & 15;
                int var10 = var2[var7] & 255;
                var6.writeShort(var2[var7]);
                var6.writeShort((short)((Block.getId(var3.getBlockAt(var8, var10, var9)) & 4095) << 4 | var3.getBlockMetadataAt(var8, var10, var9) & 15));
            }

            this.updates = var5.toByteArray();
            if (this.updates.length != var4) {
                throw new RuntimeException("Expected length " + var4 + " doesn't match received length " + this.updates.length);
            }
        } catch (IOException var11) {
            LOGGER.error("Couldn't create bulk block update packet", var11);
            this.updates = null;
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.chunkPos = new ChunkPos(var1.readVarInt(), var1.readVarInt());
        this.blockChangeCount = var1.readShort() & '\uffff';
        int var2 = var1.readInt();
        if (var2 > 0) {
            this.updates = new byte[var2];
            var1.readBytes(this.updates);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.chunkPos.x);
        var1.writeVarInt(this.chunkPos.z);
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
        return String.format("xc=%d, zc=%d, count=%d", this.chunkPos.x, this.chunkPos.z, this.blockChangeCount);
    }

    @Environment(EnvType.CLIENT)
    public ChunkPos getChunkPos() {
        return this.chunkPos;
    }

    @Environment(EnvType.CLIENT)
    public byte[] getUpdates() {
        return this.updates;
    }

    @Environment(EnvType.CLIENT)
    public int getBlockChangeCount() {
        return this.blockChangeCount;
    }
}

