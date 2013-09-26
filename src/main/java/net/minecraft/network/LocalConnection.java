package net.minecraft.network;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LocalConnection implements Connection {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final SocketAddress LOCAL_ADDRESS = new InetSocketAddress("127.0.0.1", 0);
    private final List readQueue = Collections.synchronizedList(new ArrayList());
    private LocalConnection boundConnection;
    private PacketHandler listener;
    private boolean closed;
    private String disconnectReason = "";
    private Object[] disconnectReasonArgs;
    @Environment(EnvType.CLIENT)
    private boolean paused;

    public LocalConnection(PacketHandler var1) {
        this.listener = var1;
    }

    @Override
    public void setListener(PacketHandler var1) {
        this.listener = var1;
    }

    @Override
    public void send(Packet var1) {
        if (!this.closed) {
            this.boundConnection.accept(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void stop() {
        this.boundConnection = null;
        this.listener = null;
    }

    @Environment(EnvType.CLIENT)
    public boolean isOpen() {
        return !this.closed && this.boundConnection != null;
    }

    @Override
    public void interrupt() {
    }

    @Override
    public void tick() {
        int var1 = 2500;

        while (var1-- >= 0 && !this.readQueue.isEmpty()) {
            Packet var2 = (Packet)this.readQueue.remove(0);
            var2.handle(this.listener);
        }

        if (this.readQueue.size() > var1) {
            LOGGER.warn("Memory connection overburdened; after processing 2500 packets, we still have " + this.readQueue.size() + " to go!");
        }

        if (this.closed && this.readQueue.isEmpty()) {
            this.listener.onDisconnect(this.disconnectReason, this.disconnectReasonArgs);
        }
    }

    @Override
    public SocketAddress getAddress() {
        return LOCAL_ADDRESS;
    }

    @Override
    public void close() {
        this.closed = true;
    }

    @Override
    public void disconnect(String var1, Object... var2) {
        this.closed = true;
        this.disconnectReason = var1;
        this.disconnectReasonArgs = var2;
    }

    @Override
    public int getBlockDataSendQueueSize() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public void bind(LocalConnection var1) {
        this.boundConnection = var1;
        var1.boundConnection = this;
    }

    @Environment(EnvType.CLIENT)
    public boolean isPaused() {
        return this.paused;
    }

    @Environment(EnvType.CLIENT)
    public void setPaused(boolean var1) {
        this.paused = var1;
    }

    @Environment(EnvType.CLIENT)
    public LocalConnection getBoundConnection() {
        return this.boundConnection;
    }

    public void accept(Packet var1) {
        boolean var2 = var1.canBeHandledOffMainThread();
        if (var2 && this.listener.canRunOffMainThread()) {
            var1.handle(this.listener);
        } else {
            this.readQueue.add(var1);
        }
    }
}

