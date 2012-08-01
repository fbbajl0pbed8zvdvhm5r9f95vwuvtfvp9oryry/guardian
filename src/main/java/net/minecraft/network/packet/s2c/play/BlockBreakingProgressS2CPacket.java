package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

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
    public void readFrom(DataInputStream var1) {
        this.entityId = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.progress = var1.read();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.entityId);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.write(this.progress);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onBlockBreakingProgress(this);
    }

    @Override
    public int getSize() {
        return 13;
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

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        BlockBreakingProgressS2CPacket var2 = (BlockBreakingProgressS2CPacket)var1;
        return var2.entityId == this.entityId;
    }
}

