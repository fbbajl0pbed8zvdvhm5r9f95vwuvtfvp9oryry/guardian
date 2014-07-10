package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Connection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsConnect {
    private static final Logger LOGGER = LogManager.getLogger();
    private final RealmsScreen parent;
    private volatile boolean shouldStop = false;
    private Connection connection;

    public RealmsConnect(RealmsScreen var1) {
        this.parent = var1;
    }

    public void connect(String var1, int var2) {
        new RealmsConnect__53663658(this, "Realms-connect-task", var1, var2).start();
    }

    public void disconnect() {
        this.shouldStop = true;
    }

    public void tick() {
        if (this.connection != null) {
            if (this.connection.isConnected()) {
                this.connection.tick();
            } else if (this.connection.getDisconnectReason() != null) {
                this.connection.getListener().onDisconnect(this.connection.getDisconnectReason());
            }
        }
    }
}

