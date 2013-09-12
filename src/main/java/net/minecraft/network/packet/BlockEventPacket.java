package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.network.PacketHandler;

public class BlockEventPacket extends Packet {
    public int x;
    public int y;
    public int z;
    public int type;
    public int data;
    private Block block;

    public BlockEventPacket() {
    }

    public BlockEventPacket(int var1, int var2, int var3, Block var4, int var5, int var6) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.type = var5;
        this.data = var6;
        this.block = var4;
    }

    @Override
    public void read(DataInput var1) {
        this.x = var1.readInt();
        this.y = var1.readShort();
        this.z = var1.readInt();
        this.type = var1.readUnsignedByte();
        this.data = var1.readUnsignedByte();
        this.block = Block.byId(var1.readShort() & 4095);
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.x);
        var1.writeShort(this.y);
        var1.writeInt(this.z);
        var1.write(this.type);
        var1.write(this.data);
        var1.writeShort(Block.getId(this.block) & 4095);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleBlockEvent(this);
    }

    @Override
    public int getSize() {
        return 14;
    }

    @Environment(EnvType.CLIENT)
    public Block getBlock() {
        return this.block;
    }
}

