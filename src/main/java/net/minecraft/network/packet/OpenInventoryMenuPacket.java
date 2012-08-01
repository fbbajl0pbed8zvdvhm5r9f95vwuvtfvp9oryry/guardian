package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class OpenInventoryMenuPacket extends Packet {
    public int menuId;
    public int type;
    public String displayName;
    public int size;

    public OpenInventoryMenuPacket() {
    }

    public OpenInventoryMenuPacket(int var1, int var2, String var3, int var4) {
        this.menuId = var1;
        this.type = var2;
        this.displayName = var3;
        this.size = var4;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleOpenInventoryMenu(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.menuId = var1.readByte() & 255;
        this.type = var1.readByte() & 255;
        this.displayName = readString(var1, 32);
        this.size = var1.readByte() & 255;
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.menuId & 0xFF);
        var1.writeByte(this.type & 0xFF);
        writeString(this.displayName, var1);
        var1.writeByte(this.size & 0xFF);
    }

    @Override
    public int getSize() {
        return 3 + this.displayName.length();
    }
}

