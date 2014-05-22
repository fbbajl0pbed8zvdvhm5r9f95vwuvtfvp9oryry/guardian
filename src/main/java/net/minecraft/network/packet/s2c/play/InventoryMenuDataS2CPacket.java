package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class InventoryMenuDataS2CPacket implements Packet {
    private int menuId;
    private int dataId;
    private int value;

    public InventoryMenuDataS2CPacket() {
    }

    public InventoryMenuDataS2CPacket(int var1, int var2, int var3) {
        this.menuId = var1;
        this.dataId = var2;
        this.value = var3;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleInventoryMenuData(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.menuId = var1.readUnsignedByte();
        this.dataId = var1.readShort();
        this.value = var1.readShort();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.dataId);
        var1.writeShort(this.value);
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public int getDataId() {
        return this.dataId;
    }

    @Environment(EnvType.CLIENT)
    public int getValue() {
        return this.value;
    }
}

