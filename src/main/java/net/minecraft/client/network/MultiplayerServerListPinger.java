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
import net.minecraft.class_4767;
import net.minecraft.class_4768;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.ServerAddress;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.query.QueryRequestC2SPacket;
import net.minecraft.text.LiteralText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class MultiplayerServerListPinger {
    private static final Splitter ZERO_SPLITTER = Splitter.on('\u0000').limit(6);
    private static final Logger LOGGER = LogManager.getLogger();
    private final List clientConnections = Collections.synchronizedList(Lists.newArrayList());

    public void add(ServerInfo var1) {
        ServerAddress var2 = ServerAddress.parse(var1.address);
        ClientConnection var3 = ClientConnection.connect(InetAddress.getByName(var2.getAddress()), var2.getPort(), false);
        this.clientConnections.add(var3);
        var1.label = "Pinging...";
        var1.ping = -1L;
        var1.playerListSummary = null;
        var3.setPacketListener(new class_4767(this, var1, var3));

        try {
            var3.send(new HandshakeC2SPacket(47, var2.getAddress(), var2.getPort(), NetworkState.STATUS));
            var3.send(new QueryRequestC2SPacket());
        } catch (Throwable var5) {
            LOGGER.error(var5);
        }
    }

    private void ping(ServerInfo var1) {
        ServerAddress var2 = ServerAddress.parse(var1.address);
        new Bootstrap()
            .group((EventLoopGroup)ClientConnection.field_11553.get())
            .handler(new class_4768(this, var2, var1))
            .channel(NioSocketChannel.class)
            .connect(var2.getAddress(), var2.getPort());
    }

    public void tick() {
        synchronized (this.clientConnections) {
            Iterator var2 = this.clientConnections.iterator();

            while (var2.hasNext()) {
                ClientConnection var3 = (ClientConnection)var2.next();
                if (var3.isOpen()) {
                    var3.tick();
                } else {
                    var2.remove();
                    var3.handleDisconnection();
                }
            }
        }
    }

    public void cancel() {
        synchronized (this.clientConnections) {
            Iterator var2 = this.clientConnections.iterator();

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

