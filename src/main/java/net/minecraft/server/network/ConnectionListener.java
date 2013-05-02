package net.minecraft.server.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.LocalConnection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;

public abstract class ConnectionListener {
    private final MinecraftServer server;
    private final List connections = Collections.synchronizedList(new ArrayList());
    public volatile boolean open = false;

    public ConnectionListener(MinecraftServer var1) {
        this.server = var1;
        this.open = true;
    }

    public void addConnection(ServerPlayNetworkHandler var1) {
        this.connections.add(var1);
    }

    public void close() {
        this.open = false;
    }

    public void tick() {
        for (int var1 = 0; var1 < this.connections.size(); var1++) {
            ServerPlayNetworkHandler var2 = (ServerPlayNetworkHandler)this.connections.get(var1);

            try {
                var2.tick();
            } catch (Exception var6) {
                if (var2.connection instanceof LocalConnection) {
                    CrashReport var4 = CrashReport.of(var6, "Ticking memory connection");
                    CrashReportCategory var5 = var4.addCategory("Ticking connection");
                    var5.add("Connection", new ConnectionListener__43252897(this, var2));
                    throw new CrashException(var4);
                }

                this.server.getLogger().warning("Failed to handle packet for " + var2.player.getName() + "/" + var2.player.getIp() + ": " + var6, var6);
                var2.disconnect("Internal server error");
            }

            if (var2.disconnected) {
                this.connections.remove(var1--);
            }

            var2.connection.interrupt();
        }
    }

    public MinecraftServer getServer() {
        return this.server;
    }
}

