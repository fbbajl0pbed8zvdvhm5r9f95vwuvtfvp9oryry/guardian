package net.minecraft;

import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

final class class_4898 implements Runnable {
    class_4898(Packet var1, PacketListener var2) {
        this.field_11580 = var1;
        this.field_11581 = var2;
    }

    @Override
    public void run() {
        this.field_11580.apply(this.field_11581);
    }
}

