package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;

public class SignEditorOpenS2CPacket implements Packet {
    private BlockPos pos;

    public SignEditorOpenS2CPacket() {
    }

    public SignEditorOpenS2CPacket(BlockPos var1) {
        this.pos = var1;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onSignEditorOpen(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = var1.readBlockPos();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.pos);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }
}

