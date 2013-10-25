package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class BlockBreakingProgressS2CPacket extends Packet {
    private int entityId;
    private int x;
    private int y;
    private int z;
    private int progress;

    public BlockBreakingProgressS2CPacket() {
    }

    public BlockBreakingProgressS2CPacket(int var1, int var2, int var3, int var4, int var5) {
        this.entityId = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.progress = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readVarInt();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.progress = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.entityId);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.progress);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onBlockDestroyProgress(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.entityId;
    }

    @Environment(EnvType.CLIENT)
    public int getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public int getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public int getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public int getProgress() {
        return this.progress;
    }
}

