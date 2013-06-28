package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.world.World;

public class BlockUpdateS2CPacket extends Packet {
    public int x;
    public int y;
    public int z;
    public int block;
    public int blockData;

    public BlockUpdateS2CPacket() {
        this.affectsWorld = true;
    }

    public BlockUpdateS2CPacket(int var1, int var2, int var3, World var4) {
        this.affectsWorld = true;
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.block = var4.getBlock(var1, var2, var3);
        this.blockData = var4.getBlockData(var1, var2, var3);
    }

    @Override
    public void read(DataInput var1) {
        this.x = var1.readInt();
        this.y = var1.readUnsignedByte();
        this.z = var1.readInt();
        this.block = var1.readShort();
        this.blockData = var1.readUnsignedByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.x);
        var1.write(this.y);
        var1.writeInt(this.z);
        var1.writeShort(this.block);
        var1.write(this.blockData);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onBlockUpdate(this);
    }

    @Override
    public int getSize() {
        return 11;
    }
}

