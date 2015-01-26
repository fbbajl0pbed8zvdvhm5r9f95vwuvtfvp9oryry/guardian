package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class InventoryMenuConfirmC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int menuId;
    private short actionId;
    private boolean accepted;

    public InventoryMenuConfirmC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public InventoryMenuConfirmC2SPacket(int i, short s, boolean bl) {
        this.menuId = i;
        this.actionId = s;
        this.accepted = bl;
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleInventoryMenuConfirm(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readByte();
        this.actionId = packetByteBuf.readShort();
        this.accepted = packetByteBuf.readByte() != 0;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.actionId);
        packetByteBuf.writeByte(this.accepted ? 1 : 0);
    }

    public int getMenuId() {
        return this.menuId;
    }

    public short getActionId() {
        return this.actionId;
    }
}

