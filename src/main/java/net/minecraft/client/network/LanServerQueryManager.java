package net.minecraft.client.network;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.integrated.LanServerPinger;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LanServerQueryManager {
    private static final AtomicInteger threadId = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();

    @Environment(EnvType.CLIENT)
    public static class LanServerDetector extends Thread {
        private final LanServerQueryManager.LanServerList serverList;
        private final InetAddress address;
        private final MulticastSocket socket;

        public LanServerDetector(LanServerQueryManager.LanServerList lanServerList) throws IOException {
            super("LanServerDetector #" + LanServerQueryManager.threadId.incrementAndGet());
            this.serverList = lanServerList;
            this.setDaemon(true);
            this.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LanServerQueryManager.LOGGER));
            this.socket = new MulticastSocket(4445);
            this.address = InetAddress.getByName("224.0.2.60");
            this.socket.setSoTimeout(5000);
            this.socket.joinGroup(this.address);
        }

        @Override
        public void run() {
            byte[] bs = new byte[1024];

            while (!this.isInterrupted()) {
                DatagramPacket datagramPacket = new DatagramPacket(bs, bs.length);

                try {
                    this.socket.receive(datagramPacket);
                } catch (SocketTimeoutException socketTimeoutException) {
                    continue;
                } catch (IOException iOException) {
                    LanServerQueryManager.LOGGER.error("Couldn't ping server", iOException);
                    break;
                }

                String string = new String(datagramPacket.getData(), datagramPacket.getOffset(), datagramPacket.getLength(), StandardCharsets.UTF_8);
                LanServerQueryManager.LOGGER.debug("{}: {}", datagramPacket.getAddress(), string);
                this.serverList.addServer(string, datagramPacket.getAddress());
            }

            try {
                this.socket.leaveGroup(this.address);
            } catch (IOException var4) {
            }

            this.socket.close();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class LanServerList {
        private final List<LanServerEntry> servers = Lists.newArrayList();
        private boolean dirty;

        public synchronized boolean needsUpdate() {
            return this.dirty;
        }

        public synchronized void markClean() {
            this.dirty = false;
        }

        public synchronized List<LanServerEntry> getServers() {
            return Collections.unmodifiableList(this.servers);
        }

        public synchronized void addServer(String string, InetAddress inetAddress) {
            String string2 = LanServerPinger.parseMotd(string);
            String string3 = LanServerPinger.parsePort(string);
            if (string3 != null) {
                string3 = inetAddress.getHostAddress() + ":" + string3;
                boolean bl = false;

                for (LanServerEntry lanServerEntry : this.servers) {
                    if (lanServerEntry.getAddress().equals(string3)) {
                        lanServerEntry.updatePingTime();
                        bl = true;
                        break;
                    }
                }

                if (!bl) {
                    this.servers.add(new LanServerEntry(string2, string3));
                    this.dirty = true;
                }
            }
        }
    }
}

