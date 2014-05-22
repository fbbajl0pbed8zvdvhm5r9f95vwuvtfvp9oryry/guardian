package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;

public class BlockMiningProgressS2CPacket implements Packet {
    private int id;
    private BlockPos pos;
    private int progress;

    public BlockMiningProgressS2CPacket() {
    }

    public BlockMiningProgressS2CPacket(int var1, BlockPos var2, int var3) {
        this.id = var1;
        this.pos = var2;
        this.progress = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.pos = var1.readBlockPos();
        this.progress = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeBlockPos(this.pos);
        var1.writeByte(this.progress);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleBlockMiningProgress(this);
    }

    @Environment(EnvType.CLIENT)
    public int getPlayerId() {
        return this.id;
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

