package net.minecraft.server.network.handler;

class ServerPlayNetworkHandler__6079937 implements Runnable {
    ServerPlayNetworkHandler__6079937(ServerPlayNetworkHandler var1) {
        this.f_4217435 = var1;
    }

    @Override
    public void run() {
        this.f_4217435.connection.handleDisconnection();
    }
}

