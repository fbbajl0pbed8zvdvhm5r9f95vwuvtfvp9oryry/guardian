package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entities;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.data.SyncedData__Entry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.network.PacketHandler;
import net.minecraft.util.math.MathHelper;

public class AddMobPacket extends Packet {
    public int id;
    public int type;
    public int x;
    public int y;
    public int z;
    public int velocityX;
    public int velocityY;
    public int velocityZ;
    public byte yaw;
    public byte pitch;
    public byte headYaw;
    private SyncedData syncedData;
    private List<SyncedData__Entry> dataEntries;

    public AddMobPacket() {
    }

    public AddMobPacket(MobEntity var1) {
        this.id = var1.networkId;
        this.type = (byte)Entities.getId(var1);
        this.x = var1.size.roundCoordinate(var1.x);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = var1.size.roundCoordinate(var1.z);
        this.yaw = (byte)(var1.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(var1.pitch * 256.0F / 360.0F);
        this.headYaw = (byte)(var1.headYaw * 256.0F / 360.0F);
        double var2 = 3.9;
        double var4 = var1.velocityX;
        double var6 = var1.velocityY;
        double var8 = var1.velocityZ;
        if (var4 < -var2) {
            var4 = -var2;
        }

        if (var6 < -var2) {
            var6 = -var2;
        }

        if (var8 < -var2) {
            var8 = -var2;
        }

        if (var4 > var2) {
            var4 = var2;
        }

        if (var6 > var2) {
            var6 = var2;
        }

        if (var8 > var2) {
            var8 = var2;
        }

        this.velocityX = (int)(var4 * 8000.0);
        this.velocityY = (int)(var6 * 8000.0);
        this.velocityZ = (int)(var8 * 8000.0);
        this.syncedData = var1.getSyncedData();
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.type = var1.readByte() & 255;
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
        this.headYaw = var1.readByte();
        this.velocityX = var1.readShort();
        this.velocityY = var1.readShort();
        this.velocityZ = var1.readShort();
        this.dataEntries = SyncedData.readEntries(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.type & 0xFF);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
        var1.writeByte(this.headYaw);
        var1.writeShort(this.velocityX);
        var1.writeShort(this.velocityY);
        var1.writeShort(this.velocityZ);
        this.syncedData.serialize(var1);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleAddMob(this);
    }

    @Override
    public int getSize() {
        return 26;
    }

    @Environment(EnvType.CLIENT)
    public List<SyncedData__Entry> getDataEntries() {
        if (this.dataEntries == null) {
            this.dataEntries = this.syncedData.getAll();
        }

        return this.dataEntries;
    }
}

