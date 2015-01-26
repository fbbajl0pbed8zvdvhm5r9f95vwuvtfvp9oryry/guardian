package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class InventoryMenuConfirmS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int menuId;
    private short interactionId;
    private boolean accepted;

    public InventoryMenuConfirmS2CPacket() {
    }

    public InventoryMenuConfirmS2CPacket(int i, short s, boolean bl) {
        this.menuId = i;
        this.interactionId = s;
        this.accepted = bl;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleInventoryMenuConfirm(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readUnsignedByte();
        this.interactionId = packetByteBuf.readShort();
        this.accepted = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.interactionId);
        packetByteBuf.writeBoolean(this.accepted);
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public short getActionId() {
        return this.interactionId;
    }

    @Environment(EnvType.CLIENT)
    public boolean getAccepted() {
        return this.accepted;
    }
}

