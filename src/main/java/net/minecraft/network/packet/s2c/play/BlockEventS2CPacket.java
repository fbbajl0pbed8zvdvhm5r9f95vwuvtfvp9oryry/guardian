package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class BlockEventS2CPacket extends Packet {
    public int x;
    public int y;
    public int z;
    public int type;
    public int data;
    private Block block;

    public BlockEventS2CPacket() {
    }

    public BlockEventS2CPacket(int var1, int var2, int var3, Block var4, int var5, int var6) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.type = var5;
        this.data = var6;
        this.block = var4;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readInt();
        this.y = var1.readShort();
        this.z = var1.readInt();
        this.type = var1.readUnsignedByte();
        this.data = var1.readUnsignedByte();
        this.block = Block.byId(var1.readShort() & 4095);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.x);
        var1.writeShort(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.type);
        var1.writeByte(this.data);
        var1.writeShort(Block.getId(this.block) & 4095);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleBlockEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public Block getBlock() {
        return this.block;
    }
}

