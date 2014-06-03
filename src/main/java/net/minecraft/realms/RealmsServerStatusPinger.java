package net.minecraft.realms;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1938;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.query.QueryRequestC2SPacket;
import net.minecraft.text.LiteralText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsServerStatusPinger {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List connections = Collections.synchronizedList(new ArrayList());

    public void pingServer(String var1, ServerPing var2) {
        if (var1 != null && !var1.startsWith("0.0.0.0") && !var1.isEmpty()) {
            RealmsServerAddress var3 = RealmsServerAddress.parseString(var1);
            ClientConnection var4 = ClientConnection.connect(InetAddress.getByName(var3.getHost()), var3.getPort());
            this.connections.add(var4);
            var4.setPacketListener(new class_1938(this, var2, var4, var1));

            try {
                var4.send(new HandshakeC2SPacket(RealmsSharedConstants.NETWORK_PROTOCOL_VERSION, var3.getHost(), var3.getPort(), NetworkState.STATUS));
                var4.send(new QueryRequestC2SPacket());
            } catch (Throwable var6) {
                LOGGER.error(var6);
            }
        }
    }

    public void tick() {
        synchronized (this.connections) {
            Iterator var2 = this.connections.iterator();

            while (var2.hasNext()) {
                ClientConnection var3 = (ClientConnection)var2.next();
                if (var3.isOpen()) {
                    var3.tick();
                } else {
                    var2.remove();
                    if (var3.getDisconnectReason() != null) {
                        var3.getPacketListener().onDisconnected(var3.getDisconnectReason());
                    }
                }
            }
        }
    }

    public void removeAll() {
        synchronized (this.connections) {
            Iterator var2 = this.connections.iterator();

            while (var2.hasNext()) {
                ClientConnection var3 = (ClientConnection)var2.next();
                if (var3.isOpen()) {
                    var2.remove();
                    var3.disconnect(new LiteralText("Cancelled"));
                }
            }
        }
    }
}

