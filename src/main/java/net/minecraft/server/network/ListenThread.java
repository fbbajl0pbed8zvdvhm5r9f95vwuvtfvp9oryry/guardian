package net.minecraft.server.network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.handler.ServerLoginNetworkHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ListenThread extends Thread {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List pendingConnections = Collections.synchronizedList(new ArrayList());
    private final HashMap addresses = new HashMap();
    private int connectionCounter;
    private final ServerSocket socket;
    private final MinecraftServer server;
    private ConnectionListener listener;
    private final InetAddress address;
    private final int port;

    public ListenThread(MinecraftServer var1, ConnectionListener var2, InetAddress var3, int var4) {
        super("Server Listen Thread");
        this.server = var1;
        this.listener = var2;
        this.port = var4;
        this.socket = new ServerSocket(var4, 0, var3);
        this.address = var3 == null ? this.socket.getInetAddress() : var3;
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
                    LOGGER.warn("Failed to handle packet for " + var3.getConnectionInfo() + ": " + var6, var6);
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
                ServerLoginNetworkHandler var2 = new ServerLoginNetworkHandler(this.server, var1, "Connection #" + this.connectionCounter++);
                this.addPendingConnection(var2);
            } catch (IOException var3) {
                LOGGER.error("Exception handling pending connection", var3);
            }
        }

        LOGGER.info("Closing listening thread");
    }

    private void addPendingConnection(ServerLoginNetworkHandler var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Got null pendingconnection!");
        }

        synchronized (this.pendingConnections) {
            this.pendingConnections.add(var1);
        }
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
    public int getPort() {
        return this.port;
    }
}

