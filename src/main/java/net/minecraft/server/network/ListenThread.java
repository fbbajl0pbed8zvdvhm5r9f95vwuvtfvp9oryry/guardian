package net.minecraft.server.network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.network.handler.ServerLoginNetworkHandler;

public class ListenThread extends Thread {
    private static Logger LOGGER = Logger.getLogger("Minecraft");
    private final List pendingConnections = Collections.synchronizedList(new ArrayList());
    private final HashMap addresses = new HashMap();
    private int connectionCounter = 0;
    private final ServerSocket socket;
    private ConnectionListener listener;
    private final InetAddress address;
    private final int port;

    public ListenThread(ConnectionListener var1, InetAddress var2, int var3) {
        super("Listen thread");
        this.listener = var1;
        this.port = var3;
        this.socket = new ServerSocket(var3, 0, var2);
        this.address = var2 == null ? this.socket.getInetAddress() : var2;
        this.socket.setPerformancePreferences(0, 2, 1);
    }

    public void tick() {
        synchronized (this.pendingConnections) {
            for (int var2 = 0; var2 < this.pendingConnections.size(); var2++) {
                ServerLoginNetworkHandler var3 = (ServerLoginNetworkHandler)this.pendingConnections.get(var2);

                try {
                    var3.tick();
                } catch (Exception var6) {
                    var3.disconnect("Internal server error");
                    LOGGER.log(Level.WARNING, "Failed to handle packet for " + var3.getConnectionInfo() + ": " + var6, var6);
                }

                if (var3.disconnected) {
                    this.pendingConnections.remove(var2--);
                }

                var3.connection.interrupt();
            }
        }
    }

    @Override
    public void run() {
        while (this.listener.open) {
            try {
                Socket var1 = this.socket.accept();
                InetAddress var2 = var1.getInetAddress();
                long var3 = System.currentTimeMillis();
                synchronized (this.addresses) {
                    if (this.addresses.containsKey(var2) && !isLocal(var2) && var3 - (Long)this.addresses.get(var2) < 4000L) {
                        this.addresses.put(var2, var3);
                        var1.close();
                        continue;
                    }

                    this.addresses.put(var2, var3);
                }

                ServerLoginNetworkHandler var9 = new ServerLoginNetworkHandler(this.listener.getServer(), var1, "Connection #" + this.connectionCounter++);
                this.addPendingConnection(var9);
            } catch (IOException var8) {
                var8.printStackTrace();
            }
        }

        System.out.println("Closing listening thread");
    }

    private void addPendingConnection(ServerLoginNetworkHandler var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Got null pendingconnection!");
        }

        synchronized (this.pendingConnections) {
            this.pendingConnections.add(var1);
        }
    }

    private static boolean isLocal(InetAddress var0) {
        return "127.0.0.1".equals(var0.getHostAddress());
    }

    public void close(InetAddress var1) {
        if (var1 != null) {
            synchronized (this.addresses) {
                this.addresses.remove(var1);
            }
        }
    }

    public void close() {
        try {
            this.socket.close();
        } catch (Throwable var2) {
        }
    }

    @Environment(EnvType.CLIENT)
    public InetAddress getAddress() {
        return this.address;
    }

    @Environment(EnvType.CLIENT)
    public int getPort() {
        return this.port;
    }
}

