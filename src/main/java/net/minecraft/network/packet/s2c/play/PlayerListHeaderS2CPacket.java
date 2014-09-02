package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;

public class PlayerListHeaderS2CPacket implements Packet {
    private Text header;
    private Text footer;

    public PlayerListHeaderS2CPacket() {
    }

    public PlayerListHeaderS2CPacket(Text var1) {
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

    public void apply(ClientPlayPacketListener var1) {
        var1.onPlayerListHeader(this);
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

