package net.minecraft.server.integrated;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.LocalConnection;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.ConnectionListener;
import net.minecraft.server.network.ListenThread;
import net.minecraft.util.HttpUtil;

@Environment(EnvType.CLIENT)
public class IntegratedConnectionListener extends ConnectionListener {
    private final LocalConnection connection;
    private LocalConnection playerConnection;
    private String playerName;
    private boolean connected = false;
    private ListenThread listenThread;

    public IntegratedConnectionListener(IntegratedServer var1) {
        super(var1);
        this.connection = new LocalConnection(var1.getLogger(), null);
    }

    public void setConnection(LocalConnection var1, String var2) {
        this.playerConnection = var1;
        this.playerName = var2;
    }

    public String getPort() {
        if (this.listenThread == null) {
            int var1 = -1;

            try {
                var1 = HttpUtil.getLocalPort();
            } catch (IOException var4) {
            }

            if (var1 <= 0) {
                var1 = 25564;
            }

            try {
                this.listenThread = new ListenThread(this, null, var1);
                this.listenThread.start();
            } catch (IOException var3) {
                throw var3;
            }
        }

        return this.listenThread.getAddress().getHostAddress() + ":" + this.listenThread.getPort();
    }

    @Override
    public void close() {
        super.close();
        if (this.listenThread != null) {
            this.getServer().getLogger().info("Stopping server connection");
            this.listenThread.close();
            this.listenThread.interrupt();
            this.listenThread = null;
        }
    }

    @Override
    public void tick() {
        if (this.playerConnection != null) {
            ServerPlayerEntity var1 = this.getServer().getPlayerManager().createForLogin(this.playerName);
            if (var1 != null) {
                this.connection.bind(this.playerConnection);
                this.connected = true;
                this.getServer().getPlayerManager().onLogin(this.connection, var1);
            }

            this.playerConnection = null;
            this.playerName = null;
        }

        if (this.listenThread != null) {
            this.listenThread.tick();
        }

        super.tick();
    }

    public IntegratedServer getServer() {
        return (IntegratedServer)super.getServer();
    }

    public boolean isPaused() {
        return this.connected && this.connection.getBoundConnection().isOpen() && this.connection.getBoundConnection().isPaused();
    }
}

