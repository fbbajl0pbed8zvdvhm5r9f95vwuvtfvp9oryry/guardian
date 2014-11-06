package net.minecraft.server.network.handler;

enum ServerLoginNetworkHandler__Stage {
    HELLO,
    KEY,
    AUTHENTICATING,
    READY_TO_ACCEPT,
    DELAY_ACCEPT,
    ACCEPTED;
}

