package net.minecraft.network.packet.s2c.login;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientLoginPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;

public class LoginFailS2CPacket implements Packet<ClientLoginPacketHandler> {
    private Text reason;

    public LoginFailS2CPacket() {
    }

    public LoginFailS2CPacket(Text text) {
        this.reason = text;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.reason = Text.Serializer.fromJsonLenient(packetByteBuf.readString(262144));
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeText(this.reason);
    }

    public void handle(ClientLoginPacketHandler clientLoginPacketHandler) {
        clientLoginPacketHandler.handleLoginFail(this);
    }

    @Environment(EnvType.CLIENT)
    public Text getReason() {
        return this.reason;
    }
}

