package net.minecraft.network.packet.s2c.play;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.MathHelper;

public class PlayerSpawnS2CPacket extends Packet {
    private int id;
    private GameProfile field_8560;
    private int x;
    private int y;
    private int z;
    private byte yaw;
    private byte pitch;
    private int handStackId;
    private DataTracker tracker;
    private List dataTrackerEntries;

    public PlayerSpawnS2CPacket() {
    }

    public PlayerSpawnS2CPacket(PlayerEntity var1) {
        this.id = var1.getEntityId();
        this.field_8560 = var1.getGameProfile();
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.yaw = (byte)(var1.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(var1.pitch * 256.0F / 360.0F);
        ItemStack var2 = var1.inventory.getMainHandStack();
        this.handStackId = var2 == null ? 0 : Item.getRawId(var2.getItem());
        this.tracker = var1.getDataTracker();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        UUID var2 = UUID.fromString(var1.readString(36));
        this.field_8560 = new GameProfile(var2, var1.readString(16));
        int var3 = var1.readVarInt();

        for (int var4 = 0; var4 < var3; var4++) {
            String var5 = var1.readString(32767);
            String var6 = var1.readString(32767);
            String var7 = var1.readString(32767);
            this.field_8560.getProperties().put(var5, new Property(var5, var6, var7));
        }

        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
        this.handStackId = var1.readShort();
        this.dataTrackerEntries = DataTracker.deserializePacket(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        UUID var2 = this.field_8560.getId();
        var1.method_7423(var2 == null ? "" : var2.toString());
        var1.method_7423(this.field_8560.getName());
        var1.writeVarInt(this.field_8560.getProperties().size());

        for (Property var4 : this.field_8560.getProperties().values()) {
            var1.method_7423(var4.getName());
            var1.method_7423(var4.getValue());
            var1.method_7423(var4.getSignature());
        }

        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
        var1.writeShort(this.handStackId);
        this.tracker.write(var1);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onPlayerSpawn(this);
    }

    @Environment(EnvType.CLIENT)
    public List getDataTrackerEntries() {
        if (this.dataTrackerEntries == null) {
            this.dataTrackerEntries = this.tracker.getEntries();
        }

        return this.dataTrackerEntries;
    }

    @Override
    public String dataToString() {
        return String.format(
            "id=%d, gameProfile='%s', x=%.2f, y=%.2f, z=%.2f, carried=%d",
            this.id,
            this.field_8560,
            this.x / 32.0F,
            this.y / 32.0F,
            this.z / 32.0F,
            this.handStackId
        );
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public GameProfile method_7663() {
        return this.field_8560;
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
    public int getHandStackId() {
        return this.handStackId;
    }
}

