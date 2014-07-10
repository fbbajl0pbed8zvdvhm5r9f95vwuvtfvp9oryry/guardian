package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;

public class TabListS2CPacket implements Packet {
    private Text header;
    private Text footer;

    public TabListS2CPacket() {
    }

    public TabListS2CPacket(Text var1) {
        this.header = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.header = var1.readText();
        this.footer = var1.readText();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeText(this.header);
        var1.writeText(this.footer);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleTabList(this);
    }

    @Environment(EnvType.CLIENT)
    public Text getHeader() {
        return this.header;
    }

    @Environment(EnvType.CLIENT)
    public Text getFooter() {
        return this.footer;
    }
}

