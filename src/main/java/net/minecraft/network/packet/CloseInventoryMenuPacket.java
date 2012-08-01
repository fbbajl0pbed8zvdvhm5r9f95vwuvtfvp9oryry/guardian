package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class CloseInventoryMenuPacket extends Packet {
    public int id;

    public CloseInventoryMenuPacket() {
    }

    public CloseInventoryMenuPacket(int var1) {
        this.id = var1;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleCloseInventoryMenu(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.id);
    }

    @Override
    public int getSize() {
        return 1;
    }
}

