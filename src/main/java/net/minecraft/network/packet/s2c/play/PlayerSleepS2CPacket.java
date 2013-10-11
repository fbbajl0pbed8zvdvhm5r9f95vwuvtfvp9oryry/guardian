package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class PlayerSleepS2CPacket extends Packet {
    private int id;
    private int x;
    private int y;
    private int z;

    public PlayerSleepS2CPacket() {
    }

    public PlayerSleepS2CPacket(PlayerEntity var1, int var2, int var3, int var4) {
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.id = var1.getNetworkId();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readByte();
        this.z = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.x);
        var1.writeByte(this.y);
        var1.writeInt(this.z);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerSleep(this);
    }

    @Environment(EnvType.CLIENT)
    public PlayerEntity getPlayer(World var1) {
        return (PlayerEntity)var1.getEntity(this.id);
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

