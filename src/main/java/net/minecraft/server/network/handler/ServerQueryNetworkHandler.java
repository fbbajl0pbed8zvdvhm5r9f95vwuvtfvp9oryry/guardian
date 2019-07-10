package net.minecraft.server.network.handler;

import net.minecraft.network.Connection;
import net.minecraft.network.packet.c2s.query.PingC2SPacket;
import net.minecraft.network.packet.c2s.query.ServerStatusC2SPacket;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class ServerQueryNetworkHandler implements ServerQueryPacketHandler {
    private static final Text DISCONNECT_REASON = new TranslatableText("multiplayer.status.request_handled");
    private final MinecraftServer server;
    private final Connection connection;
    private boolean hasStatusRequest;

    public ServerQueryNetworkHandler(MinecraftServer minecraftServer, Connection connection) {
        this.server = minecraftServer;
        this.connection = connection;
    }

    @Override
    public void onDisconnect(Text text) {
    }

    @Override
    public Connection getConnection() {
        return this.connection;
    }

    @Override
    public void handleServerStatus(ServerStatusC2SPacket serverStatusC2SPacket) {
        if (this.hasStatusRequest) {
            this.connection.disconnect(DISCONNECT_REASON);
        } else {
            this.hasStatusRequest = true;
            this.connection.send(new ServerStatusS2CPacket(this.server.getStatus()));
        }
    }

    @Override
    public void handlePing(PingC2SPacket pingC2SPacket) {
        this.connection.send(new PingS2CPacket(pingC2SPacket.getTime()));
        this.connection.disconnect(DISCONNECT_REASON);
    }
}

