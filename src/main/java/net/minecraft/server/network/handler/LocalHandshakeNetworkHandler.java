package net.minecraft.server.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import org.apache.commons.lang3.Validate;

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
    }

    @Override
    public void onDisconnect(Text var1) {
    }

    @Override
    public void changeProtocol(NetworkProtocol var1, NetworkProtocol var2) {
        Validate.validState(var2 == NetworkProtocol.LOGIN || var2 == NetworkProtocol.STATUS, "Unexpected protocol " + var2);
        switch (var2) {
            case LOGIN:
                this.connection.setListener(new ServerLoginNetworkHandler(this.server, this.connection));
            default:
                return;
            case STATUS:
                throw new UnsupportedOperationException("NYI");
        }
    }

    @Override
    public void tick() {
    }
}

