package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class BlockUpdateS2CPacket extends Packet {
    private int x;
    private int y;
    private int z;
    private Block block;
    private int metadata;

    public BlockUpdateS2CPacket() {
    }

    public BlockUpdateS2CPacket(int var1, int var2, int var3, World var4) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.block = var4.getBlock(var1, var2, var3);
        this.metadata = var4.getBlockMetadata(var1, var2, var3);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readInt();
        this.y = var1.readUnsignedByte();
        this.z = var1.readInt();
        this.block = Block.byId(var1.readVarInt());
        this.metadata = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.x);
        var1.writeByte(this.y);
        var1.writeInt(this.z);
        var1.writeVarInt(Block.getId(this.block));
        var1.writeByte(this.metadata);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleBlockUpdate(this);
    }

    @Override
    public String asString() {
        return String.format("type=%d, data=%d, x=%d, y=%d, z=%d", Block.getId(this.block), this.metadata, this.x, this.y, this.z);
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
    public int getBlockMetadata() {
        return this.metadata;
    }
}

