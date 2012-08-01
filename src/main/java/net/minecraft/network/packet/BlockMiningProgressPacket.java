package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class BlockMiningProgressPacket extends Packet {
    private int id;
    private int x;
    private int y;
    private int z;
    private int progress;

    public BlockMiningProgressPacket() {
    }

    public BlockMiningProgressPacket(int var1, int var2, int var3, int var4, int var5) {
        this.id = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.progress = var5;
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.progress = var1.read();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.write(this.progress);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleBlockMiningProgress(this);
    }

    @Override
    public int getSize() {
        return 13;
    }

    @Environment(EnvType.CLIENT)
    public int getPlayerId() {
        return this.id;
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
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        BlockMiningProgressPacket var2 = (BlockMiningProgressPacket)var1;
        return var2.id == this.id;
    }
}

