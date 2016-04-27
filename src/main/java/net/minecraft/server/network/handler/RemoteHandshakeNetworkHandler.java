package net.minecraft.server.network.handler;

import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginFailS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class RemoteHandshakeNetworkHandler implements ServerHandshakePacketHandler {
    private final MinecraftServer server;
    private final Connection connection;

    public RemoteHandshakeNetworkHandler(MinecraftServer minecraftServer, Connection connection) {
        this.server = minecraftServer;
        this.connection = connection;
    }

    @Override
    public void handleHandshake(HandshakeC2SPacket handshakeC2SPacket) {
        switch (handshakeC2SPacket.getUsername()) {
            case LOGIN:
                this.connection.setProtocol(NetworkProtocol.LOGIN);
                if (handshakeC2SPacket.getVersion() > 110) {
                    LiteralText literalText = new LiteralText("Outdated server! I'm still on 1.9.3-pre2");
                    this.connection.send(new LoginFailS2CPacket(literalText));
                    this.connection.disconnect(literalText);
                } else if (handshakeC2SPacket.getVersion() < 110) {
                    LiteralText literalText2 = new LiteralText("Outdated client! Please use 1.9.3-pre2");
                    this.connection.send(new LoginFailS2CPacket(literalText2));
                    this.connection.disconnect(literalText2);
                } else {
                    this.connection.setListener(new ServerLoginNetworkHandler(this.server, this.connection));
                }
                break;
            case STATUS:
                this.connection.setProtocol(NetworkProtocol.STATUS);
                this.connection.setListener(new ServerQueryNetworkHandler(this.server, this.connection));
                break;
            default:
                throw new UnsupportedOperationException("Invalid intention " + handshakeC2SPacket.getUsername());
        }
    }

    @Override
    public void onDisconnect(Text text) {
    }
}

