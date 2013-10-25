package net.minecraft.network;

import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.network.packet.Packet;

class Connection__QueuedPacket {
    private final Packet packet;
    private final GenericFutureListener[] listeners;

    public Connection__QueuedPacket(Packet var1, GenericFutureListener... var2) {
        this.packet = var1;
        this.listeners = var2;
    }
}

