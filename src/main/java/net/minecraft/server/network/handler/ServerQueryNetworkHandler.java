package net.minecraft.server.network.handler;

import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.query.PingC2SPacket;
import net.minecraft.network.packet.c2s.query.ServerStatusC2SPacket;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;

public class ServerQueryNetworkHandler implements ServerQueryPacketHandler {
    private final MinecraftServer server;
    private final Connection connection;

    public ServerQueryNetworkHandler(MinecraftServer var1, Connection var2) {
        this.server = var1;
        this.connection = var2;
    }

    @Override
    public void onDisconnect(Text var1) {
    }

    @Override
    public void changeProtocol(NetworkProtocol var1, NetworkProtocol var2) {
        if (var2 != NetworkProtocol.STATUS) {
            throw new UnsupportedOperationException("Unexpected change in protocol to " + var2);
        }
    }

    @Override
    public void tick() {
    }

    @Override
    public void handleServerStatus(ServerStatusC2SPacket var1) {
        this.connection.send(new ServerStatusS2CPacket(this.server.getStatus()));
    }

    @Override
    public void handlePing(PingC2SPacket var1) {
        this.connection.send(new PingS2CPacket(var1.getTime()));
    }
}

