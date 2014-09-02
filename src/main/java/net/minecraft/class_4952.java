package net.minecraft;

import net.minecraft.server.network.ServerPlayNetworkHandler;

class class_4952 implements Runnable {
    class_4952(ServerPlayNetworkHandler var1) {
        this.field_6088 = var1;
    }

    @Override
    public void run() {
        this.field_6088.connection.handleDisconnection();
    }
}

