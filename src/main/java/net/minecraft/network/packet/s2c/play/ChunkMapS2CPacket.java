package net.minecraft.network.packet.s2c.play;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.class_673;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.chunk.Chunk;

public class ChunkMapS2CPacket implements Packet {
    private int[] xPositions;
    private int[] zPositions;
    private class_673[] field_11611;
    private boolean notNether;

    public ChunkMapS2CPacket() {
    }

    public ChunkMapS2CPacket(List var1) {
        int var2 = var1.size();
        this.xPositions = new int[var2];
        this.zPositions = new int[var2];
        this.field_11611 = new class_673[var2];
        this.notNether = !((Chunk)var1.get(0)).getWorld().dimension.hasNoSkylight();

        for (int var3 = 0; var3 < var2; var3++) {
            Chunk var4 = (Chunk)var1.get(var3);
            class_673 var5 = ChunkDataS2CPacket.method_10660(var4, true, this.notNether, 65535);
            this.xPositions[var3] = var4.chunkX;
            this.zPositions[var3] = var4.chunkZ;
            this.field_11611[var3] = var5;
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.notNether = var1.readBoolean();
        int var2 = var1.readVarInt();
        this.xPositions = new int[var2];
        this.zPositions = new int[var2];
        this.field_11611 = new class_673[var2];

        for (int var3 = 0; var3 < var2; var3++) {
            this.xPositions[var3] = var1.readInt();
            this.zPositions[var3] = var1.readInt();
            this.field_11611[var3] = new class_673();
            this.field_11611[var3].field_2489 = var1.readShort() & '\uffff';
            this.field_11611[var3].field_2488 = new byte[ChunkDataS2CPacket.method_10659(
                Integer.bitCount(this.field_11611[var3].field_2489), this.notNether, true
            )];
        }

        for (int var4 = 0; var4 < var2; var4++) {
            var1.readBytes(this.field_11611[var4].field_2488);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBoolean(this.notNether);
        var1.writeVarInt(this.field_11611.length);

        for (int var2 = 0; var2 < this.xPositions.length; var2++) {
            var1.writeInt(this.xPositions[var2]);
            var1.writeInt(this.zPositions[var2]);
            var1.writeShort((short)(this.field_11611[var2].field_2489 & 65535));
        }

        for (int var3 = 0; var3 < this.xPositions.length; var3++) {
            var1.writeBytes(this.field_11611[var3].field_2488);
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
        return this.field_11611[var1].field_2488;
    }

    @Environment(EnvType.CLIENT)
    public int etDataSize(int var1) {
        return this.field_11611[var1].field_2489;
    }
}

