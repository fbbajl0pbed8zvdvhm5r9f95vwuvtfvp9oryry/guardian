package net.minecraft.server;

public class ServerStatus__Version {
    private final String name;
    private final int protocol;

    public ServerStatus__Version(String var1, int var2) {
        this.name = var1;
        this.protocol = var2;
    }

    public String getName() {
        return this.name;
    }

    public int getProtocol() {
        return this.protocol;
    }
}

