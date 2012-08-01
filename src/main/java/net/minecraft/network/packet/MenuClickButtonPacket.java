package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class MenuClickButtonPacket extends Packet {
    public int menuId;
    public int buttonId;

    public MenuClickButtonPacket() {
    }

    @Environment(EnvType.CLIENT)
    public MenuClickButtonPacket(int var1, int var2) {
        this.menuId = var1;
        this.buttonId = var2;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleMenuClickButton(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.menuId = var1.readByte();
        this.buttonId = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.menuId);
        var1.writeByte(this.buttonId);
    }

    @Override
    public int getSize() {
        return 2;
    }
}

