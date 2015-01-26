package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;

public class TabListS2CPacket implements Packet<ClientPlayPacketHandler> {
    private Text header;
    private Text footer;

    public TabListS2CPacket() {
    }

    public TabListS2CPacket(Text text) {
        this.header = text;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.header = packetByteBuf.readText();
        this.footer = packetByteBuf.readText();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeText(this.header);
        packetByteBuf.writeText(this.footer);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleTabList(this);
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

