package net.minecraft.server.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerPacketListener;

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
            } catch (Exception var4) {
                LOGGER.log(Level.WARNING, "Failed to handle packet: " + var4, var4);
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

