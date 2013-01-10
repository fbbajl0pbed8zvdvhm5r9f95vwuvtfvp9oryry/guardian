package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class OpenInventoryMenuPacket extends Packet {
    public int menuId;
    public int type;
    public String displayName;
    public int size;
    public boolean hasCustomName;

    public OpenInventoryMenuPacket() {
    }

    public OpenInventoryMenuPacket(int var1, int var2, String var3, int var4, boolean var5) {
        this.menuId = var1;
        this.type = var2;
        this.displayName = var3;
        this.size = var4;
        this.hasCustomName = var5;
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
        this.hasCustomName = var1.readBoolean();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.menuId & 0xFF);
        var1.writeByte(this.type & 0xFF);
        writeString(this.displayName, var1);
        var1.writeByte(this.size & 0xFF);
        var1.writeBoolean(this.hasCustomName);
    }

    @Override
    public int getSize() {
        return 4 + this.displayName.length();
    }
}

