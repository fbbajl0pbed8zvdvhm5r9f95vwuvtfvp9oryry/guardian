package net.minecraft.server;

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
import net.minecraft.network.PendingConnection;
import net.minecraft.server.network.PacketListenerManager;

public class ListenThread extends Thread {
    private static Logger LOGGER = Logger.getLogger("Minecraft");
    private final List connections = Collections.synchronizedList(new ArrayList());
    private final HashMap field_2745 = new HashMap();
    private int field_2746 = 0;
    private final ServerSocket serverSocket;
    private PacketListenerManager manager;
    private final InetAddress address;
    private final int port;

    public ListenThread(PacketListenerManager var1, InetAddress var2, int var3) {
        super("Listen thread");
        this.manager = var1;
        this.port = var3;
        this.serverSocket = new ServerSocket(var3, 0, var2);
        this.address = var2 == null ? this.serverSocket.getInetAddress() : var2;
        this.serverSocket.setPerformancePreferences(0, 2, 1);
    }

    public void method_2073() {
        synchronized (this.connections) {
            for (int var2 = 0; var2 < this.connections.size(); var2++) {
                PendingConnection var3 = (PendingConnection)this.connections.get(var2);

                try {
                    var3.tick();
                } catch (Exception var6) {
                    var3.disconnect("Internal server error");
                    LOGGER.log(Level.WARNING, "Failed to handle packet for " + var3.getUsernameAndAddress() + ": " + var6, var6);
                }

                if (var3.field_2883) {
                    this.connections.remove(var2--);
                }

                var3.connection.wakeThreads();
            }
        }
    }

    @Override
    public void run() {
        while (this.manager.running) {
            try {
                Socket var1 = this.serverSocket.accept();
                InetAddress var2 = var1.getInetAddress();
                long var3 = System.currentTimeMillis();
                synchronized (this.field_2745) {
                    if (this.field_2745.containsKey(var2) && !isLoopback(var2) && var3 - (Long)this.field_2745.get(var2) < 4000L) {
                        this.field_2745.put(var2, var3);
                        var1.close();
                        continue;
                    }

                    this.field_2745.put(var2, var3);
                }

                PendingConnection var9 = new PendingConnection(this.manager.getServer(), var1, "Connection #" + this.field_2746++);
                this.method_2074(var9);
            } catch (IOException var8) {
                var8.printStackTrace();
            }
        }

        System.out.println("Closing listening thread");
    }

    private void method_2074(PendingConnection var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Got null pendingconnection!");
        }

        synchronized (this.connections) {
            this.connections.add(var1);
        }
    }

    private static boolean isLoopback(InetAddress var0) {
        return "127.0.0.1".equals(var0.getHostAddress());
    }

    public void method_2075(InetAddress var1) {
        if (var1 != null) {
            synchronized (this.field_2745) {
                this.field_2745.remove(var1);
            }
        }
    }

    public void close() {
        try {
            this.serverSocket.close();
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

