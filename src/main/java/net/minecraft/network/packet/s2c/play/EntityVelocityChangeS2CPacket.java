package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class EntityVelocityChangeS2CPacket extends Packet {
    public int id;
    public int velocityX;
    public int velocityY;
    public int velocityZ;

    public EntityVelocityChangeS2CPacket() {
    }

    public EntityVelocityChangeS2CPacket(Entity var1) {
        this(var1.id, var1.velocityX, var1.velocityY, var1.velocityZ);
    }

    public EntityVelocityChangeS2CPacket(int var1, double var2, double var4, double var6) {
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
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.velocityX = var1.readShort();
        this.velocityY = var1.readShort();
        this.velocityZ = var1.readShort();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeShort(this.velocityX);
        var1.writeShort(this.velocityY);
        var1.writeShort(this.velocityZ);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntityVelocityUpdate(this);
    }

    @Override
    public int getSize() {
        return 10;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        EntityVelocityChangeS2CPacket var2 = (EntityVelocityChangeS2CPacket)var1;
        return var2.id == this.id;
    }
}

