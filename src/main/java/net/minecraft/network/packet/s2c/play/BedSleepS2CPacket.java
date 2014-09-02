package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BedSleepS2CPacket implements Packet {
    private int entityId;
    private BlockPos bedPos;

    public BedSleepS2CPacket() {
    }

    public BedSleepS2CPacket(PlayerEntity var1, BlockPos var2) {
        this.entityId = var1.getEntityId();
        this.bedPos = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readVarInt();
        this.bedPos = var1.readBlockPos();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.entityId);
        var1.writeBlockPos(this.bedPos);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onBedSleep(this);
    }

    @Environment(EnvType.CLIENT)
    public PlayerEntity getPlayer(World var1) {
        return (PlayerEntity)var1.getEntityById(this.entityId);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getBedPos() {
        return this.bedPos;
    }
}

