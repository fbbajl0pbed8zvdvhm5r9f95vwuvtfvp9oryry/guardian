package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;

public class WorldChunkS2CPacket implements Packet {
    private int chunkX;
    private int chunkZ;
    private WorldChunkS2CPacket__ChunkData data;
    private boolean full;

    public WorldChunkS2CPacket() {
    }

    public WorldChunkS2CPacket(WorldChunk var1, boolean var2, int var3) {
        this.chunkX = var1.chunkX;
        this.chunkZ = var1.chunkZ;
        this.full = var2;
        this.data = writeChunkData(var1, var2, var3);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.chunkX = var1.readInt();
        this.chunkZ = var1.readInt();
        this.full = var1.readBoolean();
        this.data = new WorldChunkS2CPacket__ChunkData();
        this.data.sections = var1.readShort();
        this.data.bytes = var1.readByteArray();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.chunkX);
        var1.writeInt(this.chunkZ);
        var1.writeBoolean(this.full);
        var1.writeShort((short)(this.data.sections & 65535));
        var1.writeByteArray(this.data.bytes);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleWorldChunk(this);
    }

    @Environment(EnvType.CLIENT)
    public byte[] getChunkData() {
        return this.data.bytes;
    }

    protected static int findBufferSize(int var0, boolean var1, boolean var2) {
        int var3 = var0 * 8192;
        int var4 = var0 * 4096 / 2;
        int var5 = var1 ? var0 * 4096 / 2 : 0;
        int var6 = var2 ? 256 : 0;
        return var3 + var4 + var5 + var6;
    }

    public static WorldChunkS2CPacket__ChunkData writeChunkData(WorldChunk var0, boolean var1, int var2) {
        WorldChunkSection[] var3 = var0.getSections();
        WorldChunkS2CPacket__ChunkData var4 = new WorldChunkS2CPacket__ChunkData();

        for (int var5 = 0; var5 < var3.length; var5++) {
            if (var3[var5] != null && (!var1 || !var3[var5].isEmpty()) && (var2 & 1 << var5) != 0) {
                var4.sections |= 1 << var5;
            }
        }

        var4.bytes = new byte[findBufferSize(Integer.bitCount(var4.sections), true, var1)];
        int var12 = 0;

        for (int var6 = 0; var6 < var3.length; var6++) {
            if (var3[var6] != null && (!var1 || !var3[var6].isEmpty()) && (var2 & 1 << var6) != 0) {
                char[] var7 = var3[var6].getBlockStates();

                for (char var11 : var7) {
                    var4.bytes[var12++] = (byte)(var11 & 0xFF);
                    var4.bytes[var12++] = (byte)(var11 >> '\b' & 0xFF);
                }
            }
        }

        for (int var15 = 0; var15 < var3.length; var15++) {
            if (var3[var15] != null && (!var1 || !var3[var15].isEmpty()) && (var2 & 1 << var15) != 0) {
                ChunkNibbleStorage var18 = var3[var15].getBlockLightStorage();
                System.arraycopy(var18.getData(), 0, var4.bytes, var12, var18.getData().length);
                var12 += var18.getData().length;
            }
        }

        if (!var0.getWorld().dimension.hasNoSky()) {
            for (int var16 = 0; var16 < var3.length; var16++) {
                if (var3[var16] != null && (!var1 || !var3[var16].isEmpty()) && (var2 & 1 << var16) != 0) {
                    ChunkNibbleStorage var19 = var3[var16].getSkyLightStorage();
                    System.arraycopy(var19.getData(), 0, var4.bytes, var12, var19.getData().length);
                    var12 += var19.getData().length;
                }
            }
        }

        if (var1) {
            byte[] var17 = var0.getBiomes();
            System.arraycopy(var17, 0, var4.bytes, var12, var17.length);
            var12 += var17.length;
        }

        return var4;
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
    public int getSections() {
        return this.data.sections;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFull() {
        return this.full;
    }
}

