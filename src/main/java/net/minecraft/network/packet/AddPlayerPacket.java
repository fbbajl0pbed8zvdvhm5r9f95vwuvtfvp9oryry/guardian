package net.minecraft.network.packet;

import com.mojang.authlib.GameProfile;
import java.io.DataInput;
import java.io.DataOutput;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketHandler;
import net.minecraft.util.math.MathHelper;

public class AddPlayerPacket extends Packet {
    public int id;
    public GameProfile profile;
    public int x;
    public int y;
    public int z;
    public byte yaw;
    public byte pitch;
    public int itemInHand;
    private SyncedData syncedData;
    private List dataEntries;

    public AddPlayerPacket() {
    }

    public AddPlayerPacket(PlayerEntity var1) {
        this.id = var1.networkId;
        this.profile = var1.getGameProfile();
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.yaw = (byte)(var1.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(var1.pitch * 256.0F / 360.0F);
        ItemStack var2 = var1.inventory.getSelectedItem();
        this.itemInHand = var2 == null ? 0 : Item.getId(var2.getItem());
        this.syncedData = var1.getSyncedData();
    }

    @Override
    public void read(DataInput var1) {
        this.id = var1.readInt();
        this.profile = new GameProfile(readString(var1, 36), readString(var1, 16));
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
        this.itemInHand = var1.readShort();
        this.dataEntries = SyncedData.deserialize(var1);
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.id);
        writeString(this.profile.getId(), var1);
        writeString(this.profile.getName(), var1);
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
    public List getDataEntries() {
        if (this.dataEntries == null) {
            this.dataEntries = this.syncedData.getAll();
        }

        return this.dataEntries;
    }
}

