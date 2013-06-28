package net.minecraft.server.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.IntegratedConnection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerPacketListener;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.ConnectionProvider;

public abstract class PacketListenerManager {
    private final MinecraftServer server;
    private final List packetListeners = Collections.synchronizedList(new ArrayList());
    public volatile boolean running;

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
            } catch (Exception var6) {
                if (var2.connection instanceof IntegratedConnection) {
                    CrashReport var4 = CrashReport.create(var6, "Ticking memory connection");
                    CrashReportSection var5 = var4.addElement("Ticking connection");
                    var5.add("Connection", new ConnectionProvider(this, var2));
                    throw new CrashException(var4);
                }

                this.server
                    .getLogManager()
                    .warn("Failed to handle packet for " + var2.player.getTranslationKey() + "/" + var2.player.getIp() + ": " + var6, var6);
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

