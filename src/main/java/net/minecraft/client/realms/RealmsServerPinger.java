package net.minecraft.client.realms;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkConnection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.query.ServerStatusC2SPacket;
import net.minecraft.text.LiteralText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsServerPinger {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List activeConnections = Collections.synchronizedList(new ArrayList());

    public void add(RealmsServer var1) {
        if (var1.ip != null) {
            ServerAddress var2 = ServerAddress.parse(var1.ip);
            Connection var3 = Connection.connect(InetAddress.getByName(var2.getAddress()), var2.getPort());
            this.activeConnections.add(var3);
            var3.setListener(new RealmsServerPinger__84230035(this, var1, var3));

            try {
                var3.send(new HandshakeC2SPacket(2, var2.getAddress(), var2.getPort(), NetworkProtocol.STATUS));
                var3.send(new ServerStatusC2SPacket());
            } catch (Throwable var5) {
                LOGGER.error(var5);
            }
        }
    }

    public void cancel() {
        synchronized (this.activeConnections) {
            Iterator var2 = this.activeConnections.iterator();

            while (var2.hasNext()) {
                NetworkConnection var3 = (NetworkConnection)var2.next();
                if (var3.isOpen()) {
                    var2.remove();
                    var3.disconnect(new LiteralText("Cancelled"));
                }
            }
        }
    }
}

