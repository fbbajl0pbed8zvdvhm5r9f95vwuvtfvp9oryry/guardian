package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class OpenInventoryMenuS2CPacket extends Packet {
    private int menuId;
    private int type;
    private String displayName;
    private int size;
    private boolean hasCustomName;
    private int ownerId;

    public OpenInventoryMenuS2CPacket() {
    }

    public OpenInventoryMenuS2CPacket(int var1, int var2, String var3, int var4, boolean var5) {
        this.menuId = var1;
        this.type = var2;
        this.displayName = var3;
        this.size = var4;
        this.hasCustomName = var5;
    }

    public OpenInventoryMenuS2CPacket(int var1, int var2, String var3, int var4, boolean var5, int var6) {
        this(var1, var2, var3, var4, var5);
        this.ownerId = var6;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleOpenInventoryMenu(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.menuId = var1.readUnsignedByte();
        this.type = var1.readUnsignedByte();
        this.displayName = var1.readString(32);
        this.size = var1.readUnsignedByte();
        this.hasCustomName = var1.readBoolean();
        if (this.type == 11) {
            this.ownerId = var1.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeByte(this.type);
        var1.writeString(this.displayName);
        var1.writeByte(this.size);
        var1.writeBoolean(this.hasCustomName);
        if (this.type == 11) {
            var1.writeInt(this.ownerId);
        }
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public int getMenuType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public String getDisplayName() {
        return this.displayName;
    }

    @Environment(EnvType.CLIENT)
    public int getSize() {
        return this.size;
    }

    @Environment(EnvType.CLIENT)
    public boolean getLocked() {
        return this.hasCustomName;
    }

    @Environment(EnvType.CLIENT)
    public int getOwnerId() {
        return this.ownerId;
    }
}

