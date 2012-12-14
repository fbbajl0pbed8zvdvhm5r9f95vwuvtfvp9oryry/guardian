package net.minecraft.server.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.network.LocalConnection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;

public abstract class ConnectionListener {
    public static Logger LOGGER = Logger.getLogger("Minecraft");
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
            } catch (Exception var5) {
                if (var2.connection instanceof LocalConnection) {
                    CrashReport var4 = CrashReport.of(var5, "Ticking memory connection");
                    throw new CrashException(var4);
                }

                LOGGER.log(Level.WARNING, "Failed to handle packet for " + var2.player.getName() + "/" + var2.player.getIp() + ": " + var5, var5);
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

