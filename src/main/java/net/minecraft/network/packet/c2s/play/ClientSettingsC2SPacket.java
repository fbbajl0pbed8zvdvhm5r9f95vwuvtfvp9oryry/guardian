package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.hud.ChatVisibility;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.Difficulty;

public class ClientSettingsC2SPacket extends Packet {
    private String language;
    private int viewDistance;
    private ChatVisibility field_8772;
    private boolean chatColors;
    private Difficulty field_8774;
    private boolean field_8775;

    public ClientSettingsC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientSettingsC2SPacket(String var1, int var2, ChatVisibility var3, boolean var4, Difficulty var5, boolean var6) {
        this.language = var1;
        this.viewDistance = var2;
        this.field_8772 = var3;
        this.chatColors = var4;
        this.field_8774 = var5;
        this.field_8775 = var6;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.language = var1.readString(7);
        this.viewDistance = var1.readByte();
        this.field_8772 = ChatVisibility.get(var1.readByte());
        this.chatColors = var1.readBoolean();
        this.field_8774 = Difficulty.byOrdinal(var1.readByte());
        this.field_8775 = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(this.language);
        var1.writeByte(this.viewDistance);
        var1.writeByte(this.field_8772.getId());
        var1.writeBoolean(this.chatColors);
        var1.writeByte(this.field_8774.getId());
        var1.writeBoolean(this.field_8775);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onClientSettings(this);
    }

    public String getLanguage() {
        return this.language;
    }

    public int getPlayerModelBitMask() {
        return this.viewDistance;
    }

    public ChatVisibility method_7961() {
        return this.field_8772;
    }

    public boolean hasChatColors() {
        return this.chatColors;
    }

    public Difficulty method_7963() {
        return this.field_8774;
    }

    public boolean method_7964() {
        return this.field_8775;
    }

    @Override
    public String dataToString() {
        return String.format(
            "lang='%s', view=%d, chat=%s, col=%b, difficulty=%s, cape=%b",
            this.language,
            this.viewDistance,
            this.field_8772,
            this.chatColors,
            this.field_8774,
            this.field_8775
        );
    }
}

