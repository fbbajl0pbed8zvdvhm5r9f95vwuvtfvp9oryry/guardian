package net.minecraft.client.network;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.net.InetAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.query.ServerStatusC2SPacket;
import net.minecraft.text.LiteralText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class MultiplayerServerListPinger {
    private static final Splitter ZERO_SPLITTER = Splitter.on('\u0000').limit(6);
    private static final Logger LOGGER = LogManager.getLogger();
    private final List clientConnectionList = Collections.synchronizedList(Lists.newArrayList());

    public void add(ServerListEntry var1) {
        ServerAddress var2 = ServerAddress.parse(var1.ip);
        Connection var3 = Connection.connect(InetAddress.getByName(var2.getAddress()), var2.getPort());
        this.clientConnectionList.add(var3);
        var1.motd = "Pinging...";
        var1.ping = -1L;
        var1.onlinePlayers = null;
        var3.setListener(new MultiplayerServerListPinger__64990657(this, var1, var3));

        try {
            var3.send(new HandshakeC2SPacket(28, var2.getAddress(), var2.getPort(), NetworkProtocol.STATUS));
            var3.send(new ServerStatusC2SPacket());
        } catch (Throwable var5) {
            LOGGER.error(var5);
        }
    }

    private void ping(ServerListEntry var1) {
        ServerAddress var2 = ServerAddress.parse(var1.ip);
        new Bootstrap()
            .group((EventLoopGroup)Connection.NETWORK_GROUP.get())
            .handler(new MultiplayerServerListPinger__14188739(this, var2, var1))
            .channel(NioSocketChannel.class)
            .connect(var2.getAddress(), var2.getPort());
    }

    public void tick() {
        synchronized (this.clientConnectionList) {
            Iterator var2 = this.clientConnectionList.iterator();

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

    public void cancel() {
        synchronized (this.clientConnectionList) {
            Iterator var2 = this.clientConnectionList.iterator();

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

