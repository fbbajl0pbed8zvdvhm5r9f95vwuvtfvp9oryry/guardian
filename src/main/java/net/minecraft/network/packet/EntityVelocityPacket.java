package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketHandler;

public class EntityVelocityPacket extends Packet {
    public int id;
    public int velocityX;
    public int velocityY;
    public int velocityZ;

    public EntityVelocityPacket() {
    }

    public EntityVelocityPacket(Entity var1) {
        this(var1.networkId, var1.velocityX, var1.velocityY, var1.velocityZ);
    }

    public EntityVelocityPacket(int var1, double var2, double var4, double var6) {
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
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.velocityX = var1.readShort();
        this.velocityY = var1.readShort();
        this.velocityZ = var1.readShort();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeShort(this.velocityX);
        var1.writeShort(this.velocityY);
        var1.writeShort(this.velocityZ);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityVelocity(this);
    }

    @Override
    public int getSize() {
        return 10;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        EntityVelocityPacket var2 = (EntityVelocityPacket)var1;
        return var2.id == this.id;
    }
}

