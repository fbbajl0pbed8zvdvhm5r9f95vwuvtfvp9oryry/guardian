package net.minecraft.network;

import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;

final class PacketUtils__48215440 implements Runnable {
    PacketUtils__48215440(Packet var1, PacketHandler var2) {
        this.f_54564080 = var1;
        this.f_26049944 = var2;
    }

    @Override
    public void run() {
        this.f_54564080.handle(this.f_26049944);
    }
}

