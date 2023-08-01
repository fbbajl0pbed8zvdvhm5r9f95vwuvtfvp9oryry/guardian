package net.minecraft.network.protocol.handshake;

import net.minecraft.network.ConnectionProtocol;

public enum ClientIntent {
    STATUS,
    LOGIN;

    private static final int STATUS_ID = 1;
    private static final int LOGIN_ID = 2;

    public static ClientIntent byId(int i) {
        ClientIntent var10000;
        switch (i) {
            case 1:
                var10000 = STATUS;
                break;
            case 2:
                var10000 = LOGIN;
                break;
            default:
                throw new IllegalArgumentException("Unknown connection intent: " + i);
        }

        return var10000;
    }

    public int id() {
        byte var10000;
        switch (this) {
            case STATUS:
                var10000 = 1;
                break;
            case LOGIN:
                var10000 = 2;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    public ConnectionProtocol protocol() {
        ConnectionProtocol var10000;
        switch (this) {
            case STATUS:
                var10000 = ConnectionProtocol.STATUS;
                break;
            case LOGIN:
                var10000 = ConnectionProtocol.LOGIN;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }
}

