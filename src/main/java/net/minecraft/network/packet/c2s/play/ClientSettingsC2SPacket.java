package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class ClientSettingsC2SPacket implements Packet<ServerPlayPacketHandler> {
    private String language;
    private int viewDistance;
    private PlayerEntity.ChatVisibility chatVisibility;
    private boolean chatColors;
    private int modelParts;

    public ClientSettingsC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientSettingsC2SPacket(String string, int i, PlayerEntity.ChatVisibility chatVisibility, boolean bl, int j) {
        this.language = string;
        this.viewDistance = i;
        this.chatVisibility = chatVisibility;
        this.chatColors = bl;
        this.modelParts = j;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.language = packetByteBuf.readString(7);
        this.viewDistance = packetByteBuf.readByte();
        this.chatVisibility = PlayerEntity.ChatVisibility.byIndex(packetByteBuf.readByte());
        this.chatColors = packetByteBuf.readBoolean();
        this.modelParts = packetByteBuf.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.language);
        packetByteBuf.writeByte(this.viewDistance);
        packetByteBuf.writeByte(this.chatVisibility.getIndex());
        packetByteBuf.writeBoolean(this.chatColors);
        packetByteBuf.writeByte(this.modelParts);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleClientSettings(this);
    }

    public String getLanguage() {
        return this.language;
    }

    public PlayerEntity.ChatVisibility getChatVisibility() {
        return this.chatVisibility;
    }

    public boolean getChatColors() {
        return this.chatColors;
    }

    public int getModelParts() {
        return this.modelParts;
    }
}

