package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockUpdateS2CPacket extends Packet {
    private BlockPos pos;
    private Block block;
    private int metadata;

    public BlockUpdateS2CPacket() {
    }

    public BlockUpdateS2CPacket(World var1, BlockPos var2) {
        this.pos = var2;
        this.block = var1.getBlock(var2);
        this.metadata = var1.getBlockMetadata(var2);
    }

    @Override
    public void read(PacketByteBuf var1) {
        int var2 = var1.readInt();
        short var3 = var1.readUnsignedByte();
        int var4 = var1.readInt();
        this.pos = new BlockPos(var2, var3, var4);
        this.block = Block.byId(var1.readVarInt());
        this.metadata = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.pos.getX());
        var1.writeByte(this.pos.getY());
        var1.writeInt(this.pos.getZ());
        var1.writeVarInt(Block.getId(this.block));
        var1.writeByte(this.metadata);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleBlockUpdate(this);
    }

    @Override
    public String asString() {
        return String.format("type=%d, data=%d, pos=%s", Block.getId(this.block), this.metadata, this.pos);
    }

    @Environment(EnvType.CLIENT)
    public Block getBlock() {
        return this.block;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public int getBlockMetadata() {
        return this.metadata;
    }
}

