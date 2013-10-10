package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity__ChatVisibility;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.world.Difficulty;

public class ClientSettingsC2SPacket extends Packet {
    private String language;
    private int viewDistance;
    private PlayerEntity__ChatVisibility chatVisibility;
    private boolean chatColors;
    private Difficulty difficulty;
    private boolean showCape;

    public ClientSettingsC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientSettingsC2SPacket(String var1, int var2, PlayerEntity__ChatVisibility var3, boolean var4, Difficulty var5, boolean var6) {
        this.language = var1;
        this.viewDistance = var2;
        this.chatVisibility = var3;
        this.chatColors = var4;
        this.difficulty = var5;
        this.showCape = var6;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.language = var1.readString(7);
        this.viewDistance = var1.readByte();
        this.chatVisibility = PlayerEntity__ChatVisibility.byIndex(var1.readByte());
        this.chatColors = var1.readBoolean();
        this.difficulty = Difficulty.byId(var1.readByte());
        this.showCape = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.language);
        var1.writeByte(this.viewDistance);
        var1.writeByte(this.chatVisibility.getIndex());
        var1.writeBoolean(this.chatColors);
        var1.writeByte(this.difficulty.getId());
        var1.writeBoolean(this.showCape);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleClientSettings(this);
    }

    public String getLanguage() {
        return this.language;
    }

    public int getViewDistance() {
        return this.viewDistance;
    }

    public PlayerEntity__ChatVisibility getChatVisibility() {
        return this.chatVisibility;
    }

    public boolean getChatColors() {
        return this.chatColors;
    }

    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    public boolean getShowCape() {
        return this.showCape;
    }

    @Override
    public String asString() {
        return String.format(
            "lang='%s', view=%d, chat=%s, col=%b, difficulty=%s, cape=%b",
            this.language,
            this.viewDistance,
            this.chatVisibility,
            this.chatColors,
            this.difficulty,
            this.showCape
        );
    }
}

