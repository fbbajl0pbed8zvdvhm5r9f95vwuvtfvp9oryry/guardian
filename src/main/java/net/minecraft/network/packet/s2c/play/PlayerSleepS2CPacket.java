package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PlayerSleepS2CPacket extends Packet {
    private int id;
    private BlockPos pos;

    public PlayerSleepS2CPacket() {
    }

    public PlayerSleepS2CPacket(PlayerEntity var1, BlockPos var2) {
        this.id = var1.getNetworkId();
        this.pos = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        int var2 = var1.readInt();
        byte var3 = var1.readByte();
        int var4 = var1.readInt();
        this.pos = new BlockPos(var2, var3, var4);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.pos.getX());
        var1.writeByte(this.pos.getY());
        var1.writeInt(this.pos.getZ());
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerSleep(this);
    }

    @Environment(EnvType.CLIENT)
    public PlayerEntity getPlayer(World var1) {
        return (PlayerEntity)var1.getEntity(this.id);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }
}

