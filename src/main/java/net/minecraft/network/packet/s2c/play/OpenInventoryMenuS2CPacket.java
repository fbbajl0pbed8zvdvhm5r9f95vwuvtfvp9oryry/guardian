package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class OpenInventoryMenuS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int menuId;
    private int size;
    private int ownerId;

    public OpenInventoryMenuS2CPacket() {
    }

    public OpenInventoryMenuS2CPacket(int i, int j, int k) {
        this.menuId = i;
        this.size = j;
        this.ownerId = k;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleOpenInventoryMenu(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readUnsignedByte();
        this.size = packetByteBuf.readVarInt();
        this.ownerId = packetByteBuf.readInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeVarInt(this.size);
        packetByteBuf.writeInt(this.ownerId);
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public int getSize() {
        return this.size;
    }

    @Environment(EnvType.CLIENT)
    public int getOwnerId() {
        return this.ownerId;
    }
}

