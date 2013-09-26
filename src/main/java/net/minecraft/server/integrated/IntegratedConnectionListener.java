package net.minecraft.server.integrated;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.LocalConnection;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.ConnectionListener;
import net.minecraft.server.network.ListenThread;
import net.minecraft.util.HttpUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class IntegratedConnectionListener extends ConnectionListener {
    private static final Logger f_20990447 = LogManager.getLogger();
    private final LocalConnection connection = new LocalConnection(null);
    private LocalConnection playerConnection;
    private GameProfile playerName;
    private boolean connected;
    private ListenThread listenThread;

    public IntegratedConnectionListener(IntegratedServer var1) {
        super(var1);
    }

    public void setConnection(LocalConnection var1, GameProfile var2) {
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
                this.listenThread = new ListenThread(this.getServer(), this, null, var1);
                this.listenThread.start();
            } catch (IOException var3) {
                throw var3;
            }
        }

        return String.valueOf(this.listenThread.getPort());
    }

    @Override
    public void close() {
        super.close();
        if (this.listenThread != null) {
            f_20990447.info("Stopping server connection");
            this.listenThread.close();
            this.listenThread.interrupt();
            this.listenThread = null;
        }
    }

    @Override
    public void tick() {
        if (this.playerConnection != null) {
            ServerPlayerEntity var1 = this.getServer().getPlayerManager().createForLogin(this.playerName);
            this.connection.bind(this.playerConnection);
            this.connected = true;
            this.getServer().getPlayerManager().onLogin(this.connection, var1);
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

