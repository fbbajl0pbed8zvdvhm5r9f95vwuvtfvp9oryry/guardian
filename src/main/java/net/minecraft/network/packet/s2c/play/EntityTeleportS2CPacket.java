package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public class EntityTeleportS2CPacket implements Packet {
    private int id;
    private int x;
    private int y;
    private int z;
    private byte yaw;
    private byte pitch;
    private boolean onGround;

    public EntityTeleportS2CPacket() {
    }

    public EntityTeleportS2CPacket(Entity var1) {
        this.id = var1.getNetworkId();
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.yaw = (byte)(var1.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(var1.pitch * 256.0F / 360.0F);
        this.onGround = var1.onGround;
    }

    public EntityTeleportS2CPacket(int var1, int var2, int var3, int var4, byte var5, byte var6, boolean var7) {
        this.id = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.yaw = var5;
        this.pitch = var6;
        this.onGround = var7;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
        this.onGround = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
        var1.writeBoolean(this.onGround);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityTeleport(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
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

    @Environment(EnvType.CLIENT)
    public byte getYaw() {
        return this.yaw;
    }

    @Environment(EnvType.CLIENT)
    public byte getPitch() {
        return this.pitch;
    }

    @Environment(EnvType.CLIENT)
    public boolean getOnGround() {
        return this.onGround;
    }
}

