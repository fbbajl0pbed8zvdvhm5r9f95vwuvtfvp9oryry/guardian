package net.minecraft.server.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.listener.ServerHandshakePacketListener;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class IntegratedServerHandshakeNetworkHandler implements ServerHandshakePacketListener {
    private final MinecraftServer server;
    private final ClientConnection connection;

    public IntegratedServerHandshakeNetworkHandler(MinecraftServer var1, ClientConnection var2) {
        this.server = var1;
        this.connection = var2;
    }

    @Override
    public void onHandshake(HandshakeC2SPacket var1) {
        this.connection.setState(var1.getIntendedState());
    }

    @Override
    public void onDisconnected(Text var1) {
    }

    @Override
    public void switchNetworkState(NetworkState var1, NetworkState var2) {
        Validate.validState(var2 == NetworkState.LOGIN || var2 == NetworkState.STATUS, "Unexpected protocol " + var2);
        switch (var2) {
            case LOGIN:
                this.connection.setPacketListener(new ServerLoginNetworkHandler(this.server, this.connection));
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

