package net.minecraft.client.network;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.IntegratedConnection;
import net.minecraft.server.ListenThread;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.PacketListenerManager;

@Environment(EnvType.CLIENT)
public class IntegratedServerLAN extends PacketListenerManager {
    private final IntegratedConnection EMPTY;
    private IntegratedConnection connection;
    private String username;
    private boolean field_2215 = false;
    private ListenThread listenThread;

    public IntegratedServerLAN(IntegratedServer var1) {
        super(var1);
        this.EMPTY = new IntegratedConnection(var1.getLogManager(), null);
    }

    public void setConnectionAndUsername(IntegratedConnection var1, String var2) {
        this.connection = var1;
        this.username = var2;
    }

    public String getListenAddressAndStart() {
        if (this.listenThread == null) {
            int var1 = -1;

            try {
                var1 = NetworkUtils.getFreePort();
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
    public void stop() {
        super.stop();
        if (this.listenThread != null) {
            this.getServer().getLogManager().info("Stopping server connection");
            this.listenThread.close();
            this.listenThread.interrupt();
            this.listenThread = null;
        }
    }

    @Override
    public void handlePackets() {
        if (this.connection != null) {
            ServerPlayerEntity var1 = this.getServer().getPlayerManager().createPlayer(this.username);
            if (var1 != null) {
                this.EMPTY.setOpposite(this.connection);
                this.field_2215 = true;
                this.getServer().getPlayerManager().onPlayerConnect(this.EMPTY, var1);
            }

            this.connection = null;
            this.username = null;
        }

        if (this.listenThread != null) {
            this.listenThread.method_2073();
        }

        super.handlePackets();
    }

    public IntegratedServer getServer() {
        return (IntegratedServer)super.getServer();
    }

    public boolean method_1644() {
        return this.field_2215 && this.EMPTY.getOppositeConnection().method_1778() && this.EMPTY.getOppositeConnection().isPaused();
    }
}

