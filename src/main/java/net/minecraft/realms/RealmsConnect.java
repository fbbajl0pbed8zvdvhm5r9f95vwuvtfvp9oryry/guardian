package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1937;
import net.minecraft.network.ClientConnection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsConnect {
    private static final Logger LOGGER = LogManager.getLogger();
    private final RealmsScreen onlineScreen;
    private volatile boolean aborted = false;
    private ClientConnection connection;

    public RealmsConnect(RealmsScreen var1) {
        this.onlineScreen = var1;
    }

    public void connect(String var1, int var2) {
        new class_1937(this, "Realms-connect-task", var1, var2).start();
    }

    public void abort() {
        this.aborted = true;
    }

    public void tick() {
        if (this.connection != null) {
            if (this.connection.isOpen()) {
                this.connection.tick();
            } else if (this.connection.getDisconnectReason() != null) {
                this.connection.getPacketListener().onDisconnected(this.connection.getDisconnectReason());
            }
        }
    }
}

