package net.minecraft.server.rcon;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.net.DatagramSocket;
import java.net.ServerSocket;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.dedicated.DedicatedServerAccess;
import net.minecraft.util.UncaughtExceptionLogger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class RconBase implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final AtomicInteger count = new AtomicInteger(0);
    protected boolean running;
    protected final DedicatedServerAccess server;
    protected final String description;
    protected Thread thread;
    protected final int f_42588930 = 5;
    protected final List<DatagramSocket> sockets = Lists.newArrayList();
    protected final List<ServerSocket> closeableSockets = Lists.newArrayList();

    protected RconBase(DedicatedServerAccess dedicatedServerAccess, String string) {
        this.server = dedicatedServerAccess;
        this.description = string;
        if (this.server.isDebuggingEnabled()) {
            this.warn("Debugging is enabled, performance maybe reduced!");
        }
    }

    public synchronized void start() {
        this.thread = new Thread(this, this.description + " #" + count.incrementAndGet());
        this.thread.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
        this.thread.start();
        this.running = true;
    }

    public synchronized void m_34716533() {
        this.running = false;
        if (null != this.thread) {
            int i = 0;

            while (this.thread.isAlive()) {
                try {
                    this.thread.join(1000L);
                    if (5 <= ++i) {
                        this.warn("Waited " + i + " seconds attempting force stop!");
                        this.forceClose(true);
                    } else if (this.thread.isAlive()) {
                        this.warn("Thread " + this + " (" + this.thread.getState() + ") failed to exit after " + i + " second(s)");
                        this.warn("Stack:");

                        for (StackTraceElement stackTraceElement : this.thread.getStackTrace()) {
                            this.warn(stackTraceElement.toString());
                        }

                        this.thread.interrupt();
                    }
                } catch (InterruptedException var6) {
                }
            }

            this.forceClose(true);
            this.thread = null;
        }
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

