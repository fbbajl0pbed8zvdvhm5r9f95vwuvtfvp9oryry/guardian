package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;

public class BlockBreakingProgressS2CPacket implements Packet {
    private int entityId;
    private BlockPos pos;
    private int progress;

    public BlockBreakingProgressS2CPacket() {
    }

    public BlockBreakingProgressS2CPacket(int var1, BlockPos var2, int var3) {
        this.entityId = var1;
        this.pos = var2;
        this.progress = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readVarInt();
        this.pos = var1.readBlockPos();
        this.progress = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.entityId);
        var1.writeBlockPos(this.pos);
        var1.writeByte(this.progress);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onBlockDestroyProgress(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.entityId;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public int getProgress() {
        return this.progress;
    }
}

