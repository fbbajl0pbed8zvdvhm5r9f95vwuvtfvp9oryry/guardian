package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class ClientSettingsPacket extends Packet {
    private String language;
    private int viewDistance;
    private int chatVisibility;
    private boolean chatColors;
    private int difficulty;
    private boolean showCape;

    public ClientSettingsPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientSettingsPacket(String var1, int var2, int var3, boolean var4, int var5, boolean var6) {
        this.language = var1;
        this.viewDistance = var2;
        this.chatVisibility = var3;
        this.chatColors = var4;
        this.difficulty = var5;
        this.showCape = var6;
    }

    @Override
    public void read(DataInputStream var1) {
        this.language = readString(var1, 7);
        this.viewDistance = var1.readByte();
        byte var2 = var1.readByte();
        this.chatVisibility = var2 & 7;
        this.chatColors = (var2 & 8) == 8;
        this.difficulty = var1.readByte();
        this.showCape = var1.readBoolean();
    }

    @Override
    public void write(DataOutputStream var1) {
        writeString(this.language, var1);
        var1.writeByte(this.viewDistance);
        var1.writeByte(this.chatVisibility | (this.chatColors ? 1 : 0) << 3);
        var1.writeByte(this.difficulty);
        var1.writeBoolean(this.showCape);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleClientSettings(this);
    }

    @Override
    public int getSize() {
        return 7;
    }

    public String getLanguage() {
        return this.language;
    }

    public int getViewDistance() {
        return this.viewDistance;
    }

    public int getChatVisibility() {
        return this.chatVisibility;
    }

    public boolean getChatColors() {
        return this.chatColors;
    }

    public int getDifficulty() {
        return this.difficulty;
    }

    public boolean getShowCape() {
        return this.showCape;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        return true;
    }
}

