package net.minecraft.network;

import io.netty.util.concurrent.GenericFutureListener;

class QueuedPacket {
    private final Packet packet;
    private final GenericFutureListener[] listeners;

    public QueuedPacket(Packet var1, GenericFutureListener... var2) {
        this.packet = var1;
        this.listeners = var2;
    }
}

