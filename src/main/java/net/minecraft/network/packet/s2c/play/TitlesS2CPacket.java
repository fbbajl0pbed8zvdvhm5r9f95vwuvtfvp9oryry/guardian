package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;

public class TitlesS2CPacket implements Packet<ClientPlayPacketHandler> {
    private TitlesS2CPacket.Type type;
    private Text text;
    private int fadeIn;
    private int duration;
    private int fadeOut;

    public TitlesS2CPacket() {
    }

    public TitlesS2CPacket(TitlesS2CPacket.Type type, Text text) {
        this(type, text, -1, -1, -1);
    }

    public TitlesS2CPacket(int i, int j, int k) {
        this(TitlesS2CPacket.Type.TIMES, null, i, j, k);
    }

    public TitlesS2CPacket(TitlesS2CPacket.Type type, @Nullable Text text, int i, int j, int k) {
        this.type = type;
        this.text = text;
        this.fadeIn = i;
        this.duration = j;
        this.fadeOut = k;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.type = packetByteBuf.readEnum(TitlesS2CPacket.Type.class);
        if (this.type == TitlesS2CPacket.Type.TITLE || this.type == TitlesS2CPacket.Type.SUBTITLE || this.type == TitlesS2CPacket.Type.ACTIONBAR) {
            this.text = packetByteBuf.readText();
        }

        if (this.type == TitlesS2CPacket.Type.TIMES) {
            this.fadeIn = packetByteBuf.readInt();
            this.duration = packetByteBuf.readInt();
            this.fadeOut = packetByteBuf.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.type);
        if (this.type == TitlesS2CPacket.Type.TITLE || this.type == TitlesS2CPacket.Type.SUBTITLE || this.type == TitlesS2CPacket.Type.ACTIONBAR) {
            packetByteBuf.writeText(this.text);
        }

        if (this.type == TitlesS2CPacket.Type.TIMES) {
            packetByteBuf.writeInt(this.fadeIn);
            packetByteBuf.writeInt(this.duration);
            packetByteBuf.writeInt(this.fadeOut);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleTitles(this);
    }

    @Environment(EnvType.CLIENT)
    public TitlesS2CPacket.Type getType() {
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

    public enum Type {
        TITLE,
        SUBTITLE,
        ACTIONBAR,
        TIMES,
        CLEAR,
        RESET;

        public static TitlesS2CPacket.Type byName(String string) {
            for (TitlesS2CPacket.Type type : values()) {
                if (type.name().equalsIgnoreCase(string)) {
                    return type;
                }
            }

            return TITLE;
        }

        public static String[] getNames() {
            String[] strings = new String[values().length];
            int i = 0;

            for (TitlesS2CPacket.Type type : values()) {
                strings[i++] = type.name().toLowerCase(Locale.ROOT);
            }

            return strings;
        }
    }
}

