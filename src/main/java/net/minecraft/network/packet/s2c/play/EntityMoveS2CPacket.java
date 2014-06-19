package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class EntityMoveS2CPacket implements Packet {
    protected int id;
    protected byte dx;
    protected byte dy;
    protected byte dz;
    protected byte yaw;
    protected byte pitch;
    protected boolean onGround;
    protected boolean hasAngles;

    public EntityMoveS2CPacket() {
    }

    public EntityMoveS2CPacket(int var1) {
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

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityMove(this);
    }

    @Override
    public String toString() {
        return "Entity_" + super.toString();
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World var1) {
        return var1.getEntity(this.id);
    }

    @Environment(EnvType.CLIENT)
    public byte getDx() {
        return this.dx;
    }

    @Environment(EnvType.CLIENT)
    public byte getDy() {
        return this.dy;
    }

    @Environment(EnvType.CLIENT)
    public byte getDz() {
        return this.dz;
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
    public boolean hasAngles() {
        return this.hasAngles;
    }

    @Environment(EnvType.CLIENT)
    public boolean getOnGround() {
        return this.onGround;
    }
}

