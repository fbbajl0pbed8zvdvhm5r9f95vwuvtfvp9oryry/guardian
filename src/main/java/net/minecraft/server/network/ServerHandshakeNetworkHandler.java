package net.minecraft.server.network;

import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.listener.ServerHandshakePacketListener;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginDisconnectS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class ServerHandshakeNetworkHandler implements ServerHandshakePacketListener {
    private final MinecraftServer server;
    private final ClientConnection connection;

    public ServerHandshakeNetworkHandler(MinecraftServer var1, ClientConnection var2) {
        this.server = var1;
        this.connection = var2;
    }

    @Override
    public void onHandshake(HandshakeC2SPacket var1) {
        switch (var1.getIntendedState()) {
            case LOGIN:
                this.connection.setState(NetworkState.LOGIN);
                if (var1.getProtocolVersion() > 5) {
                    LiteralText var2 = new LiteralText("Outdated server! I'm still on 1.7.10-pre2");
                    this.connection.send(new LoginDisconnectS2CPacket(var2));
                    this.connection.disconnect(var2);
                } else if (var1.getProtocolVersion() < 5) {
                    LiteralText var3 = new LiteralText("Outdated client! Please use 1.7.10-pre2");
                    this.connection.send(new LoginDisconnectS2CPacket(var3));
                    this.connection.disconnect(var3);
                } else {
                    this.connection.setPacketListener(new ServerLoginNetworkHandler(this.server, this.connection));
                }
                break;
            case STATUS:
                this.connection.setState(NetworkState.STATUS);
                this.connection.setPacketListener(new ServerQueryNetworkHandler(this.server, this.connection));
                break;
            default:
                throw new UnsupportedOperationException("Invalid intention " + var1.getIntendedState());
        }
    }

    @Override
    public void onDisconnected(Text var1) {
    }

    @Override
    public void switchNetworkState(NetworkState var1, NetworkState var2) {
        if (var2 != NetworkState.LOGIN && var2 != NetworkState.STATUS) {
            throw new UnsupportedOperationException("Invalid state " + var2);
        }
    }

    @Override
    public void tick() {
    }
}

