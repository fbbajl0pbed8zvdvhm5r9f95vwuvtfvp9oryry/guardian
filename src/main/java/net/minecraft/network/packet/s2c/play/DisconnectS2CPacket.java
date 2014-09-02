package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;

public class DisconnectS2CPacket implements Packet {
    private Text reason;

    public DisconnectS2CPacket() {
    }

    public DisconnectS2CPacket(Text var1) {
        this.reason = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.reason = var1.readText();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeText(this.reason);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onDisconnect(this);
    }

    @Environment(EnvType.CLIENT)
    public Text getReason() {
        return this.reason;
    }
}

