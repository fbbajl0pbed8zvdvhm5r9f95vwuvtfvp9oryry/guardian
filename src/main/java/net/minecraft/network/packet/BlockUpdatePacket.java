package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.network.PacketHandler;
import net.minecraft.world.World;

public class BlockUpdatePacket extends Packet {
    public int x;
    public int y;
    public int z;
    private Block block;
    public int metadata;

    public BlockUpdatePacket() {
        this.shouldDelay = true;
    }

    public BlockUpdatePacket(int var1, int var2, int var3, World var4) {
        this.shouldDelay = true;
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.block = var4.getBlock(var1, var2, var3);
        this.metadata = var4.getBlockMetadata(var1, var2, var3);
    }

    @Override
    public void read(DataInput var1) {
        this.x = var1.readInt();
        this.y = var1.readUnsignedByte();
        this.z = var1.readInt();
        this.block = Block.byId(var1.readShort());
        this.metadata = var1.readUnsignedByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.x);
        var1.write(this.y);
        var1.writeInt(this.z);
        var1.writeShort(Block.getId(this.block));
        var1.write(this.metadata);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleBlockUpdate(this);
    }

    @Override
    public int getSize() {
        return 11;
    }

    @Environment(EnvType.CLIENT)
    public Block getBlock() {
        return this.block;
    }
}

