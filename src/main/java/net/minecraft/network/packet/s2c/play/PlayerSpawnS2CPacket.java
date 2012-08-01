package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.math.MathHelper;

public class PlayerSpawnS2CPacket extends Packet {
    public int id;
    public String username;
    public int x;
    public int y;
    public int z;
    public byte yaw;
    public byte pitch;
    public int handItem;
    private DataTracker dataTracker;
    private List dataTrackerEntries;

    public PlayerSpawnS2CPacket() {
    }

    public PlayerSpawnS2CPacket(PlayerEntity var1) {
        this.id = var1.id;
        this.username = var1.username;
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.yaw = (byte)(var1.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(var1.pitch * 256.0F / 360.0F);
        ItemStack var2 = var1.inventory.getMainHandStack();
        this.handItem = var2 == null ? 0 : var2.id;
        this.dataTracker = var1.getDataTracker();
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.username = getString(var1, 16);
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
        this.handItem = var1.readShort();
        this.dataTrackerEntries = DataTracker.method_2695(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        putString(this.username, var1);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
        var1.writeShort(this.handItem);
        this.dataTracker.method_2696(var1);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onPlayerSpawn(this);
    }

    @Override
    public int getSize() {
        return 28;
    }

    @Environment(EnvType.CLIENT)
    public List getDataTrackerEntries() {
        if (this.dataTrackerEntries == null) {
            this.dataTrackerEntries = this.dataTracker.getEntries();
        }

        return this.dataTrackerEntries;
    }
}

