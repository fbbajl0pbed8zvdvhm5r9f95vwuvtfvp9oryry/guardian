package net.minecraft.server.network.handler;

import net.minecraft.SharedConstants;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginFailS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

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
                if (handshakeC2SPacket.getVersion() > SharedConstants.m_66841122().getProtocolVersion()) {
                    Text text = new TranslatableText("multiplayer.disconnect.outdated_server", SharedConstants.m_66841122().getName());
                    this.connection.send(new LoginFailS2CPacket(text));
                    this.connection.disconnect(text);
                } else if (handshakeC2SPacket.getVersion() < SharedConstants.m_66841122().getProtocolVersion()) {
                    Text text2 = new TranslatableText("multiplayer.disconnect.outdated_client", SharedConstants.m_66841122().getName());
                    this.connection.send(new LoginFailS2CPacket(text2));
                    this.connection.disconnect(text2);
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

    @Override
    public Connection getConnection() {
        return this.connection;
    }
}

