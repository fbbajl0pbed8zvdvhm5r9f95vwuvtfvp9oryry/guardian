package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class MenuClickButtonC2SPacket extends Packet {
    private int menuId;
    private int buttonId;

    public MenuClickButtonC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public MenuClickButtonC2SPacket(int var1, int var2) {
        this.menuId = var1;
        this.buttonId = var2;
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleMenuClickButton(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.menuId = var1.readByte();
        this.buttonId = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeByte(this.buttonId);
    }

    @Override
    public String asString() {
        return String.format("id=%d, button=%d", this.menuId, this.buttonId);
    }

    public int getMenuId() {
        return this.menuId;
    }

    public int getButtonId() {
        return this.buttonId;
    }
}

