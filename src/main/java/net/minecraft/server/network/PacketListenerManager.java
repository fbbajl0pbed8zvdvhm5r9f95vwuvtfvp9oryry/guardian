package net.minecraft.server.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.network.IntegratedConnection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerPacketListener;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;

public abstract class PacketListenerManager {
    public static Logger LOGGER = Logger.getLogger("Minecraft");
    private final MinecraftServer server;
    private final List packetListeners = Collections.synchronizedList(new ArrayList());
    public volatile boolean running = false;

    public PacketListenerManager(MinecraftServer var1) {
        this.server = var1;
        this.running = true;
    }

    public void addListener(ServerPacketListener var1) {
        this.packetListeners.add(var1);
    }

    public void stop() {
        this.running = false;
    }

    public void handlePackets() {
        for (int var1 = 0; var1 < this.packetListeners.size(); var1++) {
            ServerPacketListener var2 = (ServerPacketListener)this.packetListeners.get(var1);

            try {
                var2.tick();
            } catch (Exception var5) {
                if (var2.connection instanceof IntegratedConnection) {
                    CrashReport var4 = CrashReport.create(var5, "Ticking memory connection");
                    throw new CrashException(var4);
                }

                LOGGER.log(Level.WARNING, "Failed to handle packet for " + var2.player.getTranslationKey() + "/" + var2.player.getIp() + ": " + var5, var5);
                var2.disconnect("Internal server error");
            }

            if (var2.field_2895) {
                this.packetListeners.remove(var1--);
            }

            var2.connection.wakeThreads();
        }
    }

    public MinecraftServer getServer() {
        return this.server;
    }
}

