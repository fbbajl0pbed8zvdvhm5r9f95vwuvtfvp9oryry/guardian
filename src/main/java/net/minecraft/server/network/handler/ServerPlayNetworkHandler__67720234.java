package net.minecraft.server.network.handler;

class ServerPlayNetworkHandler__67720234 implements Runnable {
    ServerPlayNetworkHandler__67720234(ServerPlayNetworkHandler var1) {
        this.f_15110968 = var1;
    }

    @Override
    public void run() {
        this.f_15110968.connection.handleDisconnection();
    }
}

