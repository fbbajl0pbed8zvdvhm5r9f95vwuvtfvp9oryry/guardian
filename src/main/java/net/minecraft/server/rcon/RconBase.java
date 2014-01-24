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

@Environment(EnvType.SERVER)
public abstract class RconBase implements Runnable {
    private static final AtomicInteger count = new AtomicInteger(0);
    protected boolean running;
    protected DedicatedServerAccess server;
    protected final String description;
    protected Thread thread;
    protected int f_42588930 = 5;
    protected List sockets = Lists.newArrayList();
    protected List closeableSockets = Lists.newArrayList();

    protected RconBase(DedicatedServerAccess var1, String var2) {
        this.server = var1;
        this.description = var2;
        if (this.server.isDebuggingEnabled()) {
            this.warn("Debugging is enabled, performance maybe reduced!");
        }
    }

    public synchronized void start() {
        this.thread = new Thread(this, this.description + " #" + count.incrementAndGet());
        this.thread.start();
        this.running = true;
    }

    public boolean isRunning() {
        return this.running;
    }

    protected void log(String var1) {
        this.server.log(var1);
    }

    protected void info(String var1) {
        this.server.info(var1);
    }

    protected void warn(String var1) {
        this.server.warn(var1);
    }

    protected void logError(String var1) {
        this.server.error(var1);
    }

    protected int getCurrentPlayerCount() {
        return this.server.getPlayerCount();
    }

    protected void registerSocket(DatagramSocket var1) {
        this.log("registerSocket: " + var1);
        this.sockets.add(var1);
    }

    protected boolean closeSocket(DatagramSocket var1, boolean var2) {
        this.log("closeSocket: " + var1);
        if (null == var1) {
            return false;
        }

        boolean var3 = false;
        if (!var1.isClosed()) {
            var1.close();
            var3 = true;
        }

        if (var2) {
            this.sockets.remove(var1);
        }

        return var3;
    }

    protected boolean closeSocket(ServerSocket var1) {
        return this.closeSocket(var1, true);
    }

    protected boolean closeSocket(ServerSocket var1, boolean var2) {
        this.log("closeSocket: " + var1);
        if (null == var1) {
            return false;
        }

        boolean var3 = false;

        try {
            if (!var1.isClosed()) {
                var1.close();
                var3 = true;
            }
        } catch (IOException var5) {
            this.warn("IO: " + var5.getMessage());
        }

        if (var2) {
            this.closeableSockets.remove(var1);
        }

        return var3;
    }

    protected void forceClose() {
        this.forceClose(false);
    }

    protected void forceClose(boolean var1) {
        int var2 = 0;

        for (DatagramSocket var4 : this.sockets) {
            if (this.closeSocket(var4, false)) {
                var2++;
            }
        }

        this.sockets.clear();

        for (ServerSocket var6 : this.closeableSockets) {
            if (this.closeSocket(var6, false)) {
                var2++;
            }
        }

        this.closeableSockets.clear();
        if (var1 && 0 < var2) {
            this.warn("Force closed " + var2 + " sockets");
        }
    }
}

