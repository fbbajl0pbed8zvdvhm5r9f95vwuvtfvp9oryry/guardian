package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.World;

public class EntityS2CPacket implements Packet {
    protected int id;
    protected byte x;
    protected byte y;
    protected byte z;
    protected byte yaw;
    protected byte pitch;
    protected boolean onGround;
    protected boolean rotate;

    public EntityS2CPacket() {
    }

    public EntityS2CPacket(int var1) {
        this.id = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntityUpdate(this);
    }

    @Override
    public String toString() {
        return "Entity_" + super.toString();
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World var1) {
        return var1.getEntityById(this.id);
    }

    @Environment(EnvType.CLIENT)
    public byte getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public byte getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public byte getZ() {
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
    public boolean shouldRotate() {
        return this.rotate;
    }

    @Environment(EnvType.CLIENT)
    public boolean isOnGround() {
        return this.onGround;
    }
}

