package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketHandler;

public class BlockEntityUpdatePacket extends Packet {
    public int x;
    public int y;
    public int z;
    public int type;
    public NbtCompound nbt;

    public BlockEntityUpdatePacket() {
        this.shouldDelay = true;
    }

    public BlockEntityUpdatePacket(int var1, int var2, int var3, int var4, NbtCompound var5) {
        this.shouldDelay = true;
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.type = var4;
        this.nbt = var5;
    }

    @Override
    public void read(DataInputStream var1) {
        this.x = var1.readInt();
        this.y = var1.readShort();
        this.z = var1.readInt();
        this.type = var1.readByte();
        this.nbt = readCompound(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.x);
        var1.writeShort(this.y);
        var1.writeInt(this.z);
        var1.writeByte((byte)this.type);
        writeCompound(this.nbt, var1);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleBlockEntityUpdate(this);
    }

    @Override
    public int getSize() {
        return 25;
    }
}

