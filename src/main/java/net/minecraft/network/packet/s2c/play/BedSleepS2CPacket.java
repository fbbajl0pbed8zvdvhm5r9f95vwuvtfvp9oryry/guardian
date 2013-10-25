package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.World;

public class BedSleepS2CPacket extends Packet {
    private int entityId;
    private int x;
    private int y;
    private int z;

    public BedSleepS2CPacket() {
    }

    public BedSleepS2CPacket(PlayerEntity var1, int var2, int var3, int var4) {
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.entityId = var1.getEntityId();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readByte();
        this.z = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.entityId);
        var1.writeInt(this.x);
        var1.writeByte(this.y);
        var1.writeInt(this.z);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onBedSleep(this);
    }

    @Environment(EnvType.CLIENT)
    public PlayerEntity getPlayer(World var1) {
        return (PlayerEntity)var1.getEntityById(this.entityId);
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
}

