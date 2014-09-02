package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2586;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;

public class TitleS2CPacket implements Packet {
    private class_2586 field_11678;
    private Text title;
    private int fadeInTicks;
    private int stayTicks;
    private int fadeOutTicks;

    public TitleS2CPacket() {
    }

    public TitleS2CPacket(class_2586 var1, Text var2) {
        this(var1, var2, -1, -1, -1);
    }

    public TitleS2CPacket(int var1, int var2, int var3) {
        this(class_2586.TIMES, null, var1, var2, var3);
    }

    public TitleS2CPacket(class_2586 var1, Text var2, int var3, int var4, int var5) {
        this.field_11678 = var1;
        this.title = var2;
        this.fadeInTicks = var3;
        this.stayTicks = var4;
        this.fadeOutTicks = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_11678 = (class_2586)var1.readEnumConstant(class_2586.class);
        if (this.field_11678 == class_2586.TITLE || this.field_11678 == class_2586.SUBTITLE) {
            this.title = var1.readText();
        }

        if (this.field_11678 == class_2586.TIMES) {
            this.fadeInTicks = var1.readInt();
            this.stayTicks = var1.readInt();
            this.fadeOutTicks = var1.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeEnum(this.field_11678);
        if (this.field_11678 == class_2586.TITLE || this.field_11678 == class_2586.SUBTITLE) {
            var1.writeText(this.title);
        }

        if (this.field_11678 == class_2586.TIMES) {
            var1.writeInt(this.fadeInTicks);
            var1.writeInt(this.stayTicks);
            var1.writeInt(this.fadeOutTicks);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onTitle(this);
    }

    @Environment(EnvType.CLIENT)
    public class_2586 method_10685() {
        return this.field_11678;
    }

    @Environment(EnvType.CLIENT)
    public Text getText() {
        return this.title;
    }

    @Environment(EnvType.CLIENT)
    public int getFadeInTicks() {
        return this.fadeInTicks;
    }

    @Environment(EnvType.CLIENT)
    public int getStayTicks() {
        return this.stayTicks;
    }

    @Environment(EnvType.CLIENT)
    public int getFadeOutTicks() {
        return this.fadeOutTicks;
    }
}

