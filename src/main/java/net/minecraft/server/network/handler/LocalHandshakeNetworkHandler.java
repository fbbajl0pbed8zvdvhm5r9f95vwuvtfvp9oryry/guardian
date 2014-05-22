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

    public LocalHandshakeNetworkHandler(MinecraftServer var1, Connection var2) {
        this.server = var1;
        this.connection = var2;
    }

    @Override
    public void handleHandshake(HandshakeC2SPacket var1) {
        this.connection.setProtocol(var1.getUsername());
        this.connection.setListener(new ServerLoginNetworkHandler(this.server, this.connection));
    }

    @Override
    public void onDisconnect(Text var1) {
    }
}

