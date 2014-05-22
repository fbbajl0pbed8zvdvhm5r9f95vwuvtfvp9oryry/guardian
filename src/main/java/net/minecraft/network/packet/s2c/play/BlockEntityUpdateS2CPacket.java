package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;

public class BlockEntityUpdateS2CPacket implements Packet {
    private BlockPos pos;
    private int type;
    private NbtCompound nbt;

    public BlockEntityUpdateS2CPacket() {
    }

    public BlockEntityUpdateS2CPacket(BlockPos var1, int var2, NbtCompound var3) {
        this.pos = var1;
        this.type = var2;
        this.nbt = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = var1.readBlockPos();
        this.type = var1.readUnsignedByte();
        this.nbt = var1.readNbtCompound();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.pos);
        var1.writeByte((byte)this.type);
        var1.writeNbtCompound(this.nbt);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleBlockEntityUpdate(this);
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
    public NbtCompound getNbt() {
        return this.nbt;
    }
}

