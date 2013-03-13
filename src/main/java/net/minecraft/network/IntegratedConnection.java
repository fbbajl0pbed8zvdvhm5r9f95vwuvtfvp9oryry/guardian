package net.minecraft.network;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.logging.LogManager;

public class IntegratedConnection implements Connection {
    private static final SocketAddress LOCALHOST = new InetSocketAddress("127.0.0.1", 0);
    private final List packetQueue = Collections.synchronizedList(new ArrayList());
    private final LogManager logger;
    private IntegratedConnection oppositeConnection;
    private PacketListener packetListener;
    private boolean disconnected = false;
    private String disconnectReason = "";
    private Object[] field_2310;
    @Environment(EnvType.CLIENT)
    private boolean paused = false;

    @Environment(EnvType.CLIENT)
    public IntegratedConnection(LogManager var1, PacketListener var2) {
        this.packetListener = var2;
        this.logger = var1;
    }

    @Override
    public void setPacketListener(PacketListener var1) {
        this.packetListener = var1;
    }

    @Override
    public void send(Packet var1) {
        if (!this.disconnected) {
            this.oppositeConnection.receivePacket(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void close() {
        this.oppositeConnection = null;
        this.packetListener = null;
    }

    @Environment(EnvType.CLIENT)
    public boolean method_1778() {
        return !this.disconnected && this.oppositeConnection != null;
    }

    @Override
    public void wakeThreads() {
    }

    @Override
    public void applyQueuedPackets() {
        int var1 = 2500;

        while (var1-- >= 0 && !this.packetQueue.isEmpty()) {
            Packet var2 = (Packet)this.packetQueue.remove(0);
            var2.apply(this.packetListener);
        }

        if (this.packetQueue.size() > var1) {
            this.logger.warn("Memory connection overburdened; after processing 2500 packets, we still have " + this.packetQueue.size() + " to go!");
        }

        if (this.disconnected && this.packetQueue.isEmpty()) {
            this.packetListener.onDisconnected(this.disconnectReason, this.field_2310);
        }
    }

    @Override
    public SocketAddress getAddress() {
        return LOCALHOST;
    }

    @Override
    public void scheduleDisconnect() {
        this.disconnected = true;
    }

    @Override
    public void disconnect(String var1, Object... var2) {
        this.disconnected = true;
        this.disconnectReason = var1;
        this.field_2310 = var2;
    }

    @Override
    public int getQueuedWorldUpdates() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public void setOpposite(IntegratedConnection var1) {
        this.oppositeConnection = var1;
        var1.oppositeConnection = this;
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
    public IntegratedConnection getOppositeConnection() {
        return this.oppositeConnection;
    }

    public void receivePacket(Packet var1) {
        if (var1.canApplyAsync() && this.packetListener.method_1918()) {
            var1.apply(this.packetListener);
        } else {
            this.packetQueue.add(var1);
        }
    }
}

