package net.minecraft.network;

import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;

final class PacketUtils__6886754 implements Runnable {
    PacketUtils__6886754(Packet var1, PacketHandler var2) {
        this.f_0271267 = var1;
        this.f_0546121 = var2;
    }

    @Override
    public void run() {
        this.f_0271267.handle(this.f_0546121);
    }
}

