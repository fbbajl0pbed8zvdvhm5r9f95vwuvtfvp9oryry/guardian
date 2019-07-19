package net.minecraft.server.packs;

public enum PackType {
    CLIENT_RESOURCES("assets"),
    SERVER_DATA("data");

    private final String directory;

    private PackType(String string) {
        this.directory = string;
    }

    public String getDirectory() {
        return this.directory;
    }
}

