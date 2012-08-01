package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class InventoryMenuConfirmPacket extends Packet {
    public int menuId;
    public short interactionId;
    public boolean accepted;

    public InventoryMenuConfirmPacket() {
    }

    public InventoryMenuConfirmPacket(int var1, short var2, boolean var3) {
        this.menuId = var1;
        this.interactionId = var2;
        this.accepted = var3;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleInventoryMenuConfirm(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.menuId = var1.readByte();
        this.interactionId = var1.readShort();
        this.accepted = var1.readByte() != 0;
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.interactionId);
        var1.writeByte(this.accepted ? 1 : 0);
    }

    @Override
    public int getSize() {
        return 4;
    }
}

