package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;

public class OpenInventoryMenuS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int menuId;
    private String type;
    private Text displayName;
    private int size;
    private int ownerId;

    public OpenInventoryMenuS2CPacket() {
    }

    public OpenInventoryMenuS2CPacket(int i, String string, Text text) {
        this(i, string, text, 0);
    }

    public OpenInventoryMenuS2CPacket(int i, String string, Text text, int j) {
        this.menuId = i;
        this.type = string;
        this.displayName = text;
        this.size = j;
    }

    public OpenInventoryMenuS2CPacket(int i, String string, Text text, int j, int k) {
        this(i, string, text, j);
        this.ownerId = k;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleOpenInventoryMenu(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readUnsignedByte();
        this.type = packetByteBuf.readString(32);
        this.displayName = packetByteBuf.readText();
        this.size = packetByteBuf.readUnsignedByte();
        if (this.type.equals("EntityHorse")) {
            this.ownerId = packetByteBuf.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeString(this.type);
        packetByteBuf.writeText(this.displayName);
        packetByteBuf.writeByte(this.size);
        if (this.type.equals("EntityHorse")) {
            packetByteBuf.writeInt(this.ownerId);
        }
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public String getMenuType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public Text getDisplayName() {
        return this.displayName;
    }

    @Environment(EnvType.CLIENT)
    public int getSize() {
        return this.size;
    }

    @Environment(EnvType.CLIENT)
    public int getOwnerId() {
        return this.ownerId;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasSize() {
        return this.size > 0;
    }
}

