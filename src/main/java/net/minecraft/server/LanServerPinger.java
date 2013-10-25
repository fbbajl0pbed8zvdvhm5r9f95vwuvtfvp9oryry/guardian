package net.minecraft.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LanServerPinger extends Thread {
    private static final AtomicInteger THREAD_ID = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private final String motd;
    private final DatagramSocket socket;
    private boolean isRunning = true;
    private final String addressPort;

    public LanServerPinger(String var1, String var2) {
        super("LanServerPinger #" + THREAD_ID.incrementAndGet());
        this.motd = var1;
        this.addressPort = var2;
        this.setDaemon(true);
        this.socket = new DatagramSocket();
    }

    @Override
    public void run() {
        String var1 = createAnnouncement(this.motd, this.addressPort);
        byte[] var2 = var1.getBytes();

        while (!this.isInterrupted() && this.isRunning) {
            try {
                InetAddress var3 = InetAddress.getByName("224.0.2.60");
                DatagramPacket var4 = new DatagramPacket(var2, var2.length, var3, 4445);
                this.socket.send(var4);
            } catch (IOException var6) {
                LOGGER.warn("LanServerPinger: " + var6.getMessage());
                break;
            }

            try {
                sleep(1500L);
            } catch (InterruptedException var5) {
            }
        }
    }

    @Override
    public void interrupt() {
        super.interrupt();
        this.isRunning = false;
    }

    public static String createAnnouncement(String var0, String var1) {
        return "[MOTD]" + var0 + "[/MOTD][AD]" + var1 + "[/AD]";
    }

    public static String parseAnnouncementMotd(String var0) {
        int var1 = var0.indexOf("[MOTD]");
        if (var1 < 0) {
            return "missing no";
        }

        int var2 = var0.indexOf("[/MOTD]", var1 + "[MOTD]".length());
        return var2 < var1 ? "missing no" : var0.substring(var1 + "[MOTD]".length(), var2);
    }

    public static String parseAnnouncementAddressPort(String var0) {
        int var1 = var0.indexOf("[/MOTD]");
        if (var1 < 0) {
            return null;
        }

        int var2 = var0.indexOf("[/MOTD]", var1 + "[/MOTD]".length());
        if (var2 >= 0) {
            return null;
        }

        int var3 = var0.indexOf("[AD]", var1 + "[/MOTD]".length());
        if (var3 < 0) {
            return null;
        }

        int var4 = var0.indexOf("[/AD]", var3 + "[AD]".length());
        return var4 < var3 ? null : var0.substring(var3 + "[AD]".length(), var4);
    }
}

