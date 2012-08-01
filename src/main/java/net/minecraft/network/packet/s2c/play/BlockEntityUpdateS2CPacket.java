package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class BlockEntityUpdateS2CPacket extends Packet {
    public int x;
    public int y;
    public int z;
    public int type;
    public NbtCompound nbt;

    public BlockEntityUpdateS2CPacket() {
        this.affectsWorld = true;
    }

    public BlockEntityUpdateS2CPacket(int var1, int var2, int var3, int var4, NbtCompound var5) {
        this.affectsWorld = true;
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.type = var4;
        this.nbt = var5;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.x = var1.readInt();
        this.y = var1.readShort();
        this.z = var1.readInt();
        this.type = var1.readByte();
        this.nbt = readNbt(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.x);
        var1.writeShort(this.y);
        var1.writeInt(this.z);
        var1.writeByte((byte)this.type);
        sendNbt(this.nbt, var1);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onBlockEntityUpdate(this);
    }

    @Override
    public int getSize() {
        return 25;
    }
}

