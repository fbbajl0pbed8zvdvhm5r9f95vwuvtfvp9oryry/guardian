package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class BlockEntityUpdateS2CPacket extends Packet {
    private int x;
    private int y;
    private int z;
    private int blockEntityId;
    private NbtCompound nbt;

    public BlockEntityUpdateS2CPacket() {
    }

    public BlockEntityUpdateS2CPacket(int var1, int var2, int var3, int var4, NbtCompound var5) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.blockEntityId = var4;
        this.nbt = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readInt();
        this.y = var1.readShort();
        this.z = var1.readInt();
        this.blockEntityId = var1.readUnsignedByte();
        this.nbt = var1.readNbtCompound();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.x);
        var1.writeShort(this.y);
        var1.writeInt(this.z);
        var1.writeByte((byte)this.blockEntityId);
        var1.writeNbtCompound(this.nbt);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onBlockEntityUpdate(this);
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
    public int getBlockEntityId() {
        return this.blockEntityId;
    }

    @Environment(EnvType.CLIENT)
    public NbtCompound getNbt() {
        return this.nbt;
    }
}

