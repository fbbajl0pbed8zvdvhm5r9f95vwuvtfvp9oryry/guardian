package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.hud.ChatVisibility;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ClientSettingsC2SPacket implements Packet {
    private String language;
    private int viewDistance;
    private ChatVisibility field_8772;
    private boolean chatColors;
    private int playerModelBitMask;

    public ClientSettingsC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientSettingsC2SPacket(String var1, int var2, ChatVisibility var3, boolean var4, int var5) {
        this.language = var1;
        this.viewDistance = var2;
        this.field_8772 = var3;
        this.chatColors = var4;
        this.playerModelBitMask = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.language = var1.readString(7);
        this.viewDistance = var1.readByte();
        this.field_8772 = ChatVisibility.get(var1.readByte());
        this.chatColors = var1.readBoolean();
        this.playerModelBitMask = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.language);
        var1.writeByte(this.viewDistance);
        var1.writeByte(this.field_8772.getId());
        var1.writeBoolean(this.chatColors);
        var1.writeByte(this.playerModelBitMask);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onClientSettings(this);
    }

    public String getLanguage() {
        return this.language;
    }

    public ChatVisibility method_7961() {
        return this.field_8772;
    }

    public boolean hasChatColors() {
        return this.chatColors;
    }

    public int getPlayerModelBitMask() {
        return this.playerModelBitMask;
    }
}

