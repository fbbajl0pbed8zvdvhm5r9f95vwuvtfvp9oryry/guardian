package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class BlockEntityUpdateS2CPacket extends Packet {
    public int x;
    public int y;
    public int z;
    public int type;
    public NbtCompound nbt;

    public BlockEntityUpdateS2CPacket() {
    }

    public BlockEntityUpdateS2CPacket(int var1, int var2, int var3, int var4, NbtCompound var5) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.type = var4;
        this.nbt = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readInt();
        this.y = var1.readShort();
        this.z = var1.readInt();
        this.type = var1.readByte();
        this.nbt = var1.readNbtCompound();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.x);
        var1.writeShort(this.y);
        var1.writeInt(this.z);
        var1.writeByte((byte)this.type);
        var1.writeNbtCompound(this.nbt);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleBlockEntityUpdate(this);
    }
}

