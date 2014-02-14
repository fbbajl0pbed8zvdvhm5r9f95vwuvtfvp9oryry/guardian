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

    public RemoteHandshakeNetworkHandler(MinecraftServer var1, Connection var2) {
        this.server = var1;
        this.connection = var2;
    }

    @Override
    public void handleHandshake(HandshakeC2SPacket var1) {
        switch (var1.getUsername()) {
            case LOGIN:
                this.connection.setProtocol(NetworkProtocol.LOGIN);
                if (var1.getVersion() > 11) {
                    LiteralText var2 = new LiteralText("Outdated server! I'm still on 14w07a");
                    this.connection.send(new LoginFailS2CPacket(var2));
                    this.connection.disconnect(var2);
                } else if (var1.getVersion() < 11) {
                    LiteralText var3 = new LiteralText("Outdated client! Please use 14w07a");
                    this.connection.send(new LoginFailS2CPacket(var3));
                    this.connection.disconnect(var3);
                } else {
                    this.connection.setListener(new ServerLoginNetworkHandler(this.server, this.connection));
                }
                break;
            case STATUS:
                this.connection.setProtocol(NetworkProtocol.STATUS);
                this.connection.setListener(new ServerQueryNetworkHandler(this.server, this.connection));
                break;
            default:
                throw new UnsupportedOperationException("Invalid intention " + var1.getUsername());
        }
    }

    @Override
    public void onDisconnect(Text var1) {
    }

    @Override
    public void changeProtocol(NetworkProtocol var1, NetworkProtocol var2) {
        if (var2 != NetworkProtocol.LOGIN && var2 != NetworkProtocol.STATUS) {
            throw new UnsupportedOperationException("Invalid state " + var2);
        }
    }

    @Override
    public void tick() {
    }
}

