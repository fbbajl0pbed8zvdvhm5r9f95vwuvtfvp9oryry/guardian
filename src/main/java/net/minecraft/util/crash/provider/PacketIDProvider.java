package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.network.Packet;
import net.minecraft.server.ServerPacketListener;

class PacketIDProvider implements Callable {
    PacketIDProvider(ServerPacketListener var1, Packet var2) {
        this.field_6086 = var1;
        this.packet = var2;
    }

    public String call() {
        return String.valueOf(this.packet.getPacketId());
    }
}

