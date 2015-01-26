package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class InventoryMenuDataS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int menuId;
    private int dataId;
    private int value;

    public InventoryMenuDataS2CPacket() {
    }

    public InventoryMenuDataS2CPacket(int i, int j, int k) {
        this.menuId = i;
        this.dataId = j;
        this.value = k;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleInventoryMenuData(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readUnsignedByte();
        this.dataId = packetByteBuf.readShort();
        this.value = packetByteBuf.readShort();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.dataId);
        packetByteBuf.writeShort(this.value);
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public int getDataId() {
        return this.dataId;
    }

    @Environment(EnvType.CLIENT)
    public int getValue() {
        return this.value;
    }
}

