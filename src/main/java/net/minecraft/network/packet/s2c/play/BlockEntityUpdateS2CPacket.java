package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;

public class BlockEntityUpdateS2CPacket implements Packet {
    private BlockPos pos;
    private int blockEntityId;
    private NbtCompound nbt;

    public BlockEntityUpdateS2CPacket() {
    }

    public BlockEntityUpdateS2CPacket(BlockPos var1, int var2, NbtCompound var3) {
        this.pos = var1;
        this.blockEntityId = var2;
        this.nbt = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = var1.readBlockPos();
        this.blockEntityId = var1.readUnsignedByte();
        this.nbt = var1.readNbtCompound();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.pos);
        var1.writeByte((byte)this.blockEntityId);
        var1.writeNbtCompound(this.nbt);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onBlockEntityUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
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

