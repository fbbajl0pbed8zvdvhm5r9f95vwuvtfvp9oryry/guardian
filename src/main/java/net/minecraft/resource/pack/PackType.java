package net.minecraft.resource.pack;

public enum PackType {
    CLIENT_RESOURCES("assets"),
    SERVER_DATA("data");

    private final String dir;

    PackType(String string) {
        this.dir = string;
    }

    public String getDirectory() {
        return this.dir;
    }
}

