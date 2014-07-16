package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.net.InetAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.query.ServerStatusC2SPacket;
import net.minecraft.text.LiteralText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsServerStatusPinger {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List f_76975433 = Collections.synchronizedList(Lists.newArrayList());

    public void m_58103671(String var1, ServerPing var2) {
        if (var1 != null && !var1.startsWith("0.0.0.0") && !var1.isEmpty()) {
            RealmsServerAddress var3 = RealmsServerAddress.parse(var1);
            Connection var4 = Connection.connect(InetAddress.getByName(var3.getAddress()), var3.getPort());
            this.f_76975433.add(var4);
            var4.setListener(new RealmsServerStatusPinger__84230035(this, var2, var4, var1));

            try {
                var4.send(new HandshakeC2SPacket(RealmsSharedConstants.f_91242517, var3.getAddress(), var3.getPort(), NetworkProtocol.STATUS));
                var4.send(new ServerStatusC2SPacket());
            } catch (Throwable var6) {
                LOGGER.error(var6);
            }
        }
    }

    public void m_77795084() {
        synchronized (this.f_76975433) {
            Iterator var2 = this.f_76975433.iterator();

            while (var2.hasNext()) {
                Connection var3 = (Connection)var2.next();
                if (var3.isConnected()) {
                    var3.tick();
                } else {
                    var2.remove();
                    if (var3.getDisconnectReason() != null) {
                        var3.getListener().onDisconnect(var3.getDisconnectReason());
                    }
                }
            }
        }
    }

    public void m_67999922() {
        synchronized (this.f_76975433) {
            Iterator var2 = this.f_76975433.iterator();

            while (var2.hasNext()) {
                Connection var3 = (Connection)var2.next();
                if (var3.isConnected()) {
                    var2.remove();
                    var3.disconnect(new LiteralText("Cancelled"));
                }
            }
        }
    }
}

