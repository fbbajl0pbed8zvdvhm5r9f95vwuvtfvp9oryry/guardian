package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.data.SyncedData__Entry;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketHandler;
import net.minecraft.util.math.MathHelper;

public class AddPlayerPacket extends Packet {
    public int id;
    public String name;
    public int x;
    public int y;
    public int z;
    public byte yaw;
    public byte pitch;
    public int itemInHand;
    private SyncedData syncedData;
    private List<SyncedData__Entry> dataEntries;

    public AddPlayerPacket() {
    }

    public AddPlayerPacket(PlayerEntity var1) {
        this.id = var1.networkId;
        this.name = var1.name;
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.yaw = (byte)(var1.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(var1.pitch * 256.0F / 360.0F);
        ItemStack var2 = var1.inventory.getSelectedItem();
        this.itemInHand = var2 == null ? 0 : var2.id;
        this.syncedData = var1.getSyncedData();
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.name = readString(var1, 16);
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
        this.itemInHand = var1.readShort();
        this.dataEntries = SyncedData.readEntries(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        writeString(this.name, var1);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
        var1.writeShort(this.itemInHand);
        this.syncedData.serialize(var1);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleAddPlayer(this);
    }

    @Override
    public int getSize() {
        return 28;
    }

    @Environment(EnvType.CLIENT)
    public List<SyncedData__Entry> getDataEntries() {
        if (this.dataEntries == null) {
            this.dataEntries = this.syncedData.getAll();
        }

        return this.dataEntries;
    }
}

