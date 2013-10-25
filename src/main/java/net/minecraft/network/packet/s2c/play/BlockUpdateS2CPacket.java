package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.World;

public class BlockUpdateS2CPacket extends Packet {
    private int x;
    private int y;
    private int z;
    private Block block;
    private int data;

    public BlockUpdateS2CPacket() {
    }

    public BlockUpdateS2CPacket(int var1, int var2, int var3, World var4) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.block = var4.getBlock(var1, var2, var3);
        this.data = var4.getBlockData(var1, var2, var3);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readInt();
        this.y = var1.readUnsignedByte();
        this.z = var1.readInt();
        this.block = Block.getById(var1.readVarInt());
        this.data = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.x);
        var1.writeByte(this.y);
        var1.writeInt(this.z);
        var1.writeVarInt(Block.getIdByBlock(this.block));
        var1.writeByte(this.data);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onBlockUpdate(this);
    }

    @Override
    public String dataToString() {
        return String.format("type=%d, data=%d, x=%d, y=%d, z=%d", Block.getIdByBlock(this.block), this.data, this.x, this.y, this.z);
    }

    @Environment(EnvType.CLIENT)
    public Block getBlock() {
        return this.block;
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
    public int getBlockData() {
        return this.data;
    }
}

