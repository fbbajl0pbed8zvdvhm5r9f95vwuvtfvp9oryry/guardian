package net.minecraft.server.dedicated;

import java.net.InetAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ConnectionListener;
import net.minecraft.server.network.ListenThread;

public class DedicatedConnectionListener extends ConnectionListener {
    private final ListenThread listenThread;

    public DedicatedConnectionListener(MinecraftServer var1, InetAddress var2, int var3) {
        super(var1);
        this.listenThread = new ListenThread(var1, this, var2, var3);
        this.listenThread.start();
    }

    @Override
    public void close() {
        super.close();
        this.listenThread.close();
        this.listenThread.interrupt();
    }

    @Override
    public void tick() {
        this.listenThread.tick();
        super.tick();
    }

    @Environment(EnvType.CLIENT)
    public DedicatedServer getServer() {
        return (DedicatedServer)super.getServer();
    }

    public void close(InetAddress var1) {
        this.listenThread.close(var1);
    }
}

