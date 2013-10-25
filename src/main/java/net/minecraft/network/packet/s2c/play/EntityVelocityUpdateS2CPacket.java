package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class EntityVelocityUpdateS2CPacket extends Packet {
    private int id;
    private int velocityX;
    private int velocityY;
    private int velocityZ;

    public EntityVelocityUpdateS2CPacket() {
    }

    public EntityVelocityUpdateS2CPacket(Entity var1) {
        this(var1.getEntityId(), var1.velocityX, var1.velocityY, var1.velocityZ);
    }

    public EntityVelocityUpdateS2CPacket(int var1, double var2, double var4, double var6) {
        this.id = var1;
        double var8 = 3.9;
        if (var2 < -var8) {
            var2 = -var8;
        }

        if (var4 < -var8) {
            var4 = -var8;
        }

        if (var6 < -var8) {
            var6 = -var8;
        }

        if (var2 > var8) {
            var2 = var8;
        }

        if (var4 > var8) {
            var4 = var8;
        }

        if (var6 > var8) {
            var6 = var8;
        }

        this.velocityX = (int)(var2 * 8000.0);
        this.velocityY = (int)(var4 * 8000.0);
        this.velocityZ = (int)(var6 * 8000.0);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.velocityX = var1.readShort();
        this.velocityY = var1.readShort();
        this.velocityZ = var1.readShort();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeShort(this.velocityX);
        var1.writeShort(this.velocityY);
        var1.writeShort(this.velocityZ);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onVelocityUpdate(this);
    }

    @Override
    public String dataToString() {
        return String.format("id=%d, x=%.2f, y=%.2f, z=%.2f", this.id, this.velocityX / 8000.0F, this.velocityY / 8000.0F, this.velocityZ / 8000.0F);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getVelocityX() {
        return this.velocityX;
    }

    @Environment(EnvType.CLIENT)
    public int getVelocityY() {
        return this.velocityY;
    }

    @Environment(EnvType.CLIENT)
    public int getVelocityZ() {
        return this.velocityZ;
    }
}

