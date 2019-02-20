package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.player.ChatVisibility;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class ClientSettingsC2SPacket implements Packet<ServerPlayPacketHandler> {
    private String language;
    private int viewDistance;
    private ChatVisibility chatVisibility;
    private boolean chatColors;
    private int modelParts;
    private Arm mainArm;

    public ClientSettingsC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientSettingsC2SPacket(String string, int i, ChatVisibility chatVisibility, boolean bl, int j, Arm arm) {
        this.language = string;
        this.viewDistance = i;
        this.chatVisibility = chatVisibility;
        this.chatColors = bl;
        this.modelParts = j;
        this.mainArm = arm;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.language = packetByteBuf.readString(16);
        this.viewDistance = packetByteBuf.readByte();
        this.chatVisibility = packetByteBuf.readEnum(ChatVisibility.class);
        this.chatColors = packetByteBuf.readBoolean();
        this.modelParts = packetByteBuf.readUnsignedByte();
        this.mainArm = packetByteBuf.readEnum(Arm.class);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.language);
        packetByteBuf.writeByte(this.viewDistance);
        packetByteBuf.writeEnum(this.chatVisibility);
        packetByteBuf.writeBoolean(this.chatColors);
        packetByteBuf.writeByte(this.modelParts);
        packetByteBuf.writeEnum(this.mainArm);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleClientSettings(this);
    }

    public String getLanguage() {
        return this.language;
    }

    public ChatVisibility getChatVisibility() {
        return this.chatVisibility;
    }

    public boolean getChatColors() {
        return this.chatColors;
    }

    public int getModelParts() {
        return this.modelParts;
    }

    public Arm getMainArm() {
        return this.mainArm;
    }
}

