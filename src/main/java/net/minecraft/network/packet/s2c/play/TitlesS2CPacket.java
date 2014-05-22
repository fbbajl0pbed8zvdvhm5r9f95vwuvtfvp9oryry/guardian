package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;

public class TitlesS2CPacket implements Packet {
    private TitlesS2CPacket__Type type;
    private Text text;
    private int fadeIn;
    private int duration;
    private int fadeOut;

    public TitlesS2CPacket() {
    }

    public TitlesS2CPacket(TitlesS2CPacket__Type var1, Text var2) {
        this(var1, var2, -1, -1, -1);
    }

    public TitlesS2CPacket(int var1, int var2, int var3) {
        this(TitlesS2CPacket__Type.TIMES, null, var1, var2, var3);
    }

    public TitlesS2CPacket(TitlesS2CPacket__Type var1, Text var2, int var3, int var4, int var5) {
        this.type = var1;
        this.text = var2;
        this.fadeIn = var3;
        this.duration = var4;
        this.fadeOut = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.type = (TitlesS2CPacket__Type)var1.readEnum(TitlesS2CPacket__Type.class);
        if (this.type == TitlesS2CPacket__Type.TITLE || this.type == TitlesS2CPacket__Type.SUBTITLE) {
            this.text = var1.readText();
        }

        if (this.type == TitlesS2CPacket__Type.TIMES) {
            this.fadeIn = var1.readInt();
            this.duration = var1.readInt();
            this.fadeOut = var1.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeEnum(this.type);
        if (this.type == TitlesS2CPacket__Type.TITLE || this.type == TitlesS2CPacket__Type.SUBTITLE) {
            var1.writeText(this.text);
        }

        if (this.type == TitlesS2CPacket__Type.TIMES) {
            var1.writeInt(this.fadeIn);
            var1.writeInt(this.duration);
            var1.writeInt(this.fadeOut);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleTitles(this);
    }

    @Environment(EnvType.CLIENT)
    public TitlesS2CPacket__Type getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public Text getText() {
        return this.text;
    }

    @Environment(EnvType.CLIENT)
    public int getFadeIn() {
        return this.fadeIn;
    }

    @Environment(EnvType.CLIENT)
    public int getDuration() {
        return this.duration;
    }

    @Environment(EnvType.CLIENT)
    public int getFadeOut() {
        return this.fadeOut;
    }
}

