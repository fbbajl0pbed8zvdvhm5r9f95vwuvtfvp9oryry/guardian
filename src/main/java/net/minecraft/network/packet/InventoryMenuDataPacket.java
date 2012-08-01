package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class InventoryMenuDataPacket extends Packet {
    public int menuId;
    public int dataId;
    public int value;

    public InventoryMenuDataPacket() {
    }

    public InventoryMenuDataPacket(int var1, int var2, int var3) {
        this.menuId = var1;
        this.dataId = var2;
        this.value = var3;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleInventoryMenuData(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.menuId = var1.readByte();
        this.dataId = var1.readShort();
        this.value = var1.readShort();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.dataId);
        var1.writeShort(this.value);
    }

    @Override
    public int getSize() {
        return 5;
    }
}

