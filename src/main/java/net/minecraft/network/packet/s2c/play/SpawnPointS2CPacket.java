package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;

public class SpawnPointS2CPacket extends Packet {
    private BlockPos pos;

    public SpawnPointS2CPacket() {
    }

    public SpawnPointS2CPacket(BlockPos var1) {
        this.pos = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = var1.readBlockPos();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.pos);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleSpawnPoint(this);
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return false;
    }

    @Override
    public String asString() {
        return String.format("pos=" + this.pos);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }
}

