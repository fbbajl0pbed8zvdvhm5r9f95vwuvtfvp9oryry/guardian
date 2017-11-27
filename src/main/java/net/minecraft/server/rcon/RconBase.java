package net.minecraft.server.rcon;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.net.DatagramSocket;
import java.net.ServerSocket;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServerAccess;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public abstract class RconBase implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final AtomicInteger count = new AtomicInteger(0);
    protected boolean running;
    protected DedicatedServerAccess server;
    protected final String description;
    protected Thread thread;
    protected int f_42588930 = 5;
    protected List<DatagramSocket> sockets = Lists.newArrayList();
    protected List<ServerSocket> closeableSockets = Lists.newArrayList();

    protected RconBase(DedicatedServerAccess dedicatedServerAccess, String string) {
        this.server = dedicatedServerAccess;
        this.description = string;
        if (this.server.isDebuggingEnabled()) {
            this.warn("Debugging is enabled, performance maybe reduced!");
        }
    }

    public synchronized void start() {
        this.thread = new Thread(this, this.description + " #" + count.incrementAndGet());
        this.thread.setUncaughtExceptionHandler((thread, throwable) -> LOGGER.error(thread.getName(), throwable));
        this.thread.start();
        this.running = true;
    }

    public boolean isRunning() {
        return this.running;
    }

    protected void log(String string) {
        this.server.log(string);
    }

    protected void info(String string) {
        this.server.info(string);
    }

    protected void warn(String string) {
        this.server.warn(string);
    }

    protected void logError(String string) {
        this.server.error(string);
    }

    protected int getCurrentPlayerCount() {
        return this.server.getPlayerCount();
    }

    protected void registerSocket(DatagramSocket datagramSocket) {
        this.log("registerSocket: " + datagramSocket);
        this.sockets.add(datagramSocket);
    }

    protected boolean closeSocket(DatagramSocket datagramSocket, boolean bl) {
        this.log("closeSocket: " + datagramSocket);
        if (null == datagramSocket) {
            return false;
        }

        boolean bl2 = false;
        if (!datagramSocket.isClosed()) {
            datagramSocket.close();
            bl2 = true;
        }

        if (bl) {
            this.sockets.remove(datagramSocket);
        }

        return bl2;
    }

    protected boolean closeSocket(ServerSocket serverSocket) {
        return this.closeSocket(serverSocket, true);
    }

    protected boolean closeSocket(ServerSocket serverSocket, boolean bl) {
        this.log("closeSocket: " + serverSocket);
        if (null == serverSocket) {
            return false;
        }

        boolean bl2 = false;

        try {
            if (!serverSocket.isClosed()) {
                serverSocket.close();
                bl2 = true;
            }
        } catch (IOException iOException) {
            this.warn("IO: " + iOException.getMessage());
        }

        if (bl) {
            this.closeableSockets.remove(serverSocket);
        }

        return bl2;
    }

    protected void forceClose() {
        this.forceClose(false);
    }

    protected void forceClose(boolean bl) {
        int i = 0;

        for (DatagramSocket datagramSocket : this.sockets) {
            if (this.closeSocket(datagramSocket, false)) {
                i++;
            }
        }

        this.sockets.clear();

        for (ServerSocket serverSocket : this.closeableSockets) {
            if (this.closeSocket(serverSocket, false)) {
                i++;
            }
        }

        this.closeableSockets.clear();
        if (bl && 0 < i) {
            this.warn("Force closed " + i + " sockets");
        }
    }
}

