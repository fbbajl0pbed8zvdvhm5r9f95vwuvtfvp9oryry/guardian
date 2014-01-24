package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity__ChatVisibility;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class ClientSettingsC2SPacket extends Packet {
    private String language;
    private int viewDistance;
    private PlayerEntity__ChatVisibility chatVisibility;
    private boolean chatColors;
    private int modelParts;

    public ClientSettingsC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientSettingsC2SPacket(String var1, int var2, PlayerEntity__ChatVisibility var3, boolean var4, int var5) {
        this.language = var1;
        this.viewDistance = var2;
        this.chatVisibility = var3;
        this.chatColors = var4;
        this.modelParts = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.language = var1.readString(7);
        this.viewDistance = var1.readByte();
        this.chatVisibility = PlayerEntity__ChatVisibility.byIndex(var1.readByte());
        this.chatColors = var1.readBoolean();
        this.modelParts = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.language);
        var1.writeByte(this.viewDistance);
        var1.writeByte(this.chatVisibility.getIndex());
        var1.writeBoolean(this.chatColors);
        var1.writeByte(this.modelParts);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleClientSettings(this);
    }

    public String getLanguage() {
        return this.language;
    }

    public PlayerEntity__ChatVisibility getChatVisibility() {
        return this.chatVisibility;
    }

    public boolean getChatColors() {
        return this.chatColors;
    }

    public int getModelParts() {
        return this.modelParts;
    }

    @Override
    public String asString() {
        return String.format(
            "lang='%s', view=%d, chat=%s, col=%b, modelCustomisation=%b",
            this.language,
            this.viewDistance,
            this.chatVisibility,
            this.chatColors,
            this.modelParts
        );
    }
}

