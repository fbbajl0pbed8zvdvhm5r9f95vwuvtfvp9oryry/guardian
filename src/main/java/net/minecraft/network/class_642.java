package net.minecraft.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.math.MathHelper;

public class class_642 extends Packet {
    public int field_2373;
    public int field_2374;
    public int field_2375;
    public int field_2376;
    public int field_2377;
    public int field_2378;
    public int field_2379;
    public int field_2380;
    public byte field_2381;
    public byte field_2382;
    public byte field_2383;
    private DataTracker field_2384;
    private List field_2385;

    public class_642() {
    }

    public class_642(MobEntity var1) {
        this.field_2373 = var1.id;
        this.field_2374 = (byte)EntityType.getIdByEntity(var1);
        this.field_2375 = var1.field_3232.method_2565(var1.x);
        this.field_2376 = MathHelper.floor(var1.y * 32.0);
        this.field_2377 = var1.field_3232.method_2565(var1.z);
        this.field_2381 = (byte)(var1.yaw * 256.0F / 360.0F);
        this.field_2382 = (byte)(var1.pitch * 256.0F / 360.0F);
        this.field_2383 = (byte)(var1.field_3315 * 256.0F / 360.0F);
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

        this.field_2378 = (int)(var4 * 8000.0);
        this.field_2379 = (int)(var6 * 8000.0);
        this.field_2380 = (int)(var8 * 8000.0);
        this.field_2384 = var1.getDataTracker();
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.field_2373 = var1.readInt();
        this.field_2374 = var1.readByte() & 255;
        this.field_2375 = var1.readInt();
        this.field_2376 = var1.readInt();
        this.field_2377 = var1.readInt();
        this.field_2381 = var1.readByte();
        this.field_2382 = var1.readByte();
        this.field_2383 = var1.readByte();
        this.field_2378 = var1.readShort();
        this.field_2379 = var1.readShort();
        this.field_2380 = var1.readShort();
        this.field_2385 = DataTracker.method_2695(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.field_2373);
        var1.writeByte(this.field_2374 & 0xFF);
        var1.writeInt(this.field_2375);
        var1.writeInt(this.field_2376);
        var1.writeInt(this.field_2377);
        var1.writeByte(this.field_2381);
        var1.writeByte(this.field_2382);
        var1.writeByte(this.field_2383);
        var1.writeShort(this.field_2378);
        var1.writeShort(this.field_2379);
        var1.writeShort(this.field_2380);
        this.field_2384.method_2696(var1);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.method_1851(this);
    }

    @Override
    public int getSize() {
        return 26;
    }

    @Environment(EnvType.CLIENT)
    public List method_1798() {
        if (this.field_2385 == null) {
            this.field_2385 = this.field_2384.getEntries();
        }

        return this.field_2385;
    }
}

