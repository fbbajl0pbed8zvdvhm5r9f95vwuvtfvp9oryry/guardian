package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;

public class BlockMiningProgressS2CPacket extends Packet {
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
        int var2 = var1.readInt();
        int var3 = var1.readInt();
        int var4 = var1.readInt();
        this.pos = new BlockPos(var2, var3, var4);
        this.progress = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeInt(this.pos.getX());
        var1.writeInt(this.pos.getY());
        var1.writeInt(this.pos.getZ());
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

