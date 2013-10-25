package net.minecraft.server.network;

import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.listener.ServerQueryPacketListener;
import net.minecraft.network.packet.c2s.query.QueryPingC2SPacket;
import net.minecraft.network.packet.c2s.query.QueryRequestC2SPacket;
import net.minecraft.network.packet.s2c.query.QueryPongS2CPacket;
import net.minecraft.network.packet.s2c.query.QueryResponseS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;

public class ServerQueryNetworkHandler implements ServerQueryPacketListener {
    private final MinecraftServer server;
    private final ClientConnection connection;

    public ServerQueryNetworkHandler(MinecraftServer var1, ClientConnection var2) {
        this.server = var1;
        this.connection = var2;
    }

    @Override
    public void onDisconnected(Text var1) {
    }

    @Override
    public void switchNetworkState(NetworkState var1, NetworkState var2) {
        if (var2 != NetworkState.STATUS) {
            throw new UnsupportedOperationException("Unexpected change in protocol to " + var2);
        }
    }

    @Override
    public void tick() {
    }

    @Override
    public void onRequest(QueryRequestC2SPacket var1) {
        this.connection.send(new QueryResponseS2CPacket(this.server.getServerMetadata()));
    }

    @Override
    public void onPing(QueryPingC2SPacket var1) {
        this.connection.send(new QueryPongS2CPacket(var1.getStartTime()));
    }
}

