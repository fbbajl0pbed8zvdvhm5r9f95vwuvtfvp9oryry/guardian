package net.minecraft.network;

public enum ConnectionProtocol {
    HANDSHAKING("handshake"),
    PLAY("play"),
    STATUS("status"),
    LOGIN("login"),
    CONFIGURATION("configuration");

    private final String id;

    ConnectionProtocol(final String string) {
        this.id = string;
    }

    public String id() {
        return this.id;
    }
}

