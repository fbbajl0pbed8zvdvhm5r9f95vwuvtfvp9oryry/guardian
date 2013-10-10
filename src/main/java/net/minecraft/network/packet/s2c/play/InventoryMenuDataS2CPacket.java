package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class InventoryMenuDataS2CPacket extends Packet {
    public int menuId;
    public int dataId;
    public int value;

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
        this.menuId = var1.readByte();
        this.dataId = var1.readShort();
        this.value = var1.readShort();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.dataId);
        var1.writeShort(this.value);
    }
}

