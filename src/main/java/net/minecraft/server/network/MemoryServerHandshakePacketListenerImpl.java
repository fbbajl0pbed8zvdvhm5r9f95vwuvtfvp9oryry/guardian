package net.minecraft.server.network;

import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.protocol.handshake.ClientIntent;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TheGame;

public class MemoryServerHandshakePacketListenerImpl implements ServerHandshakePacketListener {
    private final MinecraftServer server;
    private final Connection connection;

    public MemoryServerHandshakePacketListenerImpl(MinecraftServer minecraftServer, Connection connection) {
        this.server = minecraftServer;
        this.connection = connection;
    }

    @Override
    public void handleIntention(ClientIntentionPacket clientIntentionPacket) {
        if (clientIntentionPacket.intention() != ClientIntent.LOGIN) {
            throw new UnsupportedOperationException("Invalid intention " + clientIntentionPacket.intention());
        }

        TheGame theGame = this.server.theGame();
        if (theGame == null) {
            throw new IllegalStateException("Not really running, what's up?");
        }

        this.connection.setupInboundProtocol(LoginProtocols.SERVERBOUND, new ServerLoginPacketListenerImpl(theGame, this.connection, false));
        this.connection.setupOutboundProtocol(LoginProtocols.CLIENTBOUND);
    }

    @Override
    public void onDisconnect(DisconnectionDetails disconnectionDetails) {
    }

    @Override
    public boolean isAcceptingMessages() {
        return this.connection.isConnected();
    }
}

