package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;

public class OpenInventoryMenuS2CPacket extends Packet {
    private int menuId;
    private String type;
    private Text displayName;
    private int size;
    private int ownerId;

    public OpenInventoryMenuS2CPacket() {
    }

    public OpenInventoryMenuS2CPacket(int var1, String var2, Text var3) {
        this(var1, var2, var3, 0);
    }

    public OpenInventoryMenuS2CPacket(int var1, String var2, Text var3, int var4) {
        this.menuId = var1;
        this.type = var2;
        this.displayName = var3;
        this.size = var4;
    }

    public OpenInventoryMenuS2CPacket(int var1, String var2, Text var3, int var4, int var5) {
        this(var1, var2, var3, var4);
        this.ownerId = var5;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleOpenInventoryMenu(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.menuId = var1.readUnsignedByte();
        this.type = var1.readString(32);
        this.displayName = Text__Serializer.fromJson(var1.readString(32767));
        this.size = var1.readUnsignedByte();
        if (this.type.equals("EntityHorse")) {
            this.ownerId = var1.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeString(this.type);
        var1.writeString(Text__Serializer.toJson(this.displayName));
        var1.writeByte(this.size);
        if (this.type.equals("EntityHorse")) {
            var1.writeInt(this.ownerId);
        }
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public String getMenuType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public Text getDisplayName() {
        return this.displayName;
    }

    @Environment(EnvType.CLIENT)
    public int getSize() {
        return this.size;
    }

    @Environment(EnvType.CLIENT)
    public int getOwnerId() {
        return this.ownerId;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasSize() {
        return this.size > 0;
    }
}

