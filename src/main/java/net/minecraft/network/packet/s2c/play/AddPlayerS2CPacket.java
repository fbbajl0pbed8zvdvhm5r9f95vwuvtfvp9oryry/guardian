package net.minecraft.network.packet.s2c.play;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public class AddPlayerS2CPacket extends Packet {
    private int id;
    private GameProfile profile;
    private int x;
    private int y;
    private int z;
    private byte yaw;
    private byte pitch;
    private int itemInHand;
    private SyncedData syncedData;
    private List dataEntries;

    public AddPlayerS2CPacket() {
    }

    public AddPlayerS2CPacket(PlayerEntity var1) {
        this.id = var1.getNetworkId();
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
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        UUID var2 = UUID.fromString(var1.readString(36));
        this.profile = new GameProfile(var2, var1.readString(16));
        int var3 = var1.readVarInt();

        for (int var4 = 0; var4 < var3; var4++) {
            String var5 = var1.readString(32767);
            String var6 = var1.readString(32767);
            String var7 = var1.readString(32767);
            this.profile.getProperties().put(var5, new Property(var5, var6, var7));
        }

        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
        this.itemInHand = var1.readShort();
        this.dataEntries = SyncedData.read(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        UUID var2 = this.profile.getId();
        var1.writeString(var2 == null ? "" : var2.toString());
        var1.writeString(this.profile.getName());
        var1.writeVarInt(this.profile.getProperties().size());

        for (Property var4 : this.profile.getProperties().values()) {
            var1.writeString(var4.getName());
            var1.writeString(var4.getValue());
            var1.writeString(var4.getSignature() == null ? "" : var4.getSignature());
        }

        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
        var1.writeShort(this.itemInHand);
        this.syncedData.write(var1);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleAddPlayer(this);
    }

    @Environment(EnvType.CLIENT)
    public List getDataEntries() {
        if (this.dataEntries == null) {
            this.dataEntries = this.syncedData.getAll();
        }

        return this.dataEntries;
    }

    @Override
    public String asString() {
        return String.format(
            "id=%d, gameProfile='%s', x=%.2f, y=%.2f, z=%.2f, carried=%d",
            this.id,
            this.profile,
            this.x / 32.0F,
            this.y / 32.0F,
            this.z / 32.0F,
            this.itemInHand
        );
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public GameProfile getProfile() {
        return this.profile;
    }

    @Environment(EnvType.CLIENT)
    public int getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public int getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public int getZ() {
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
    public int getMainHandItem() {
        return this.itemInHand;
    }
}

