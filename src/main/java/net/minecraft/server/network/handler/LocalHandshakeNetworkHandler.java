package net.minecraft.server.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Connection;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class LocalHandshakeNetworkHandler implements ServerHandshakePacketHandler {
    private final MinecraftServer server;
    private final Connection connection;

    public LocalHandshakeNetworkHandler(MinecraftServer minecraftServer, Connection connection) {
        this.server = minecraftServer;
        this.connection = connection;
    }

    @Override
    public void handleHandshake(HandshakeC2SPacket handshakeC2SPacket) {
        this.connection.setProtocol(handshakeC2SPacket.getUsername());
        this.connection.setListener(new ServerLoginNetworkHandler(this.server, this.connection));
    }

    @Override
    public void onDisconnect(Text text) {
    }

    @Override
    public Connection getConnection() {
        return this.connection;
    }
}

