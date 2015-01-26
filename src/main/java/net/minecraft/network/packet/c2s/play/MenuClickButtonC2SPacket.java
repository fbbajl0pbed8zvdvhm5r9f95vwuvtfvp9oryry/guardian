package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class MenuClickButtonC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int menuId;
    private int buttonId;

    public MenuClickButtonC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public MenuClickButtonC2SPacket(int i, int j) {
        this.menuId = i;
        this.buttonId = j;
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleMenuClickButton(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readByte();
        this.buttonId = packetByteBuf.readByte();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeByte(this.buttonId);
    }

    public int getMenuId() {
        return this.menuId;
    }

    public int getButtonId() {
        return this.buttonId;
    }
}

