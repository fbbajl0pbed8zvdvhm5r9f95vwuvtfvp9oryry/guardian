package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;

public class BlockEventS2CPacket implements Packet {
    private BlockPos pos;
    private int type;
    private int data;
    private Block block;

    public BlockEventS2CPacket() {
    }

    public BlockEventS2CPacket(BlockPos var1, Block var2, int var3, int var4) {
        this.pos = var1;
        this.type = var3;
        this.data = var4;
        this.block = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = var1.readBlockPos();
        this.type = var1.readUnsignedByte();
        this.data = var1.readUnsignedByte();
        this.block = Block.byId(var1.readVarInt() & 4095);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.pos);
        var1.writeByte(this.type);
        var1.writeByte(this.data);
        var1.writeVarInt(Block.getId(this.block) & 4095);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleBlockEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public int getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public int getData() {
        return this.data;
    }

    @Environment(EnvType.CLIENT)
    public Block getBlock() {
        return this.block;
    }
}

