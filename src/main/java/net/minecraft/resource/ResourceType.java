package net.minecraft.resource;

public enum ResourceType {
    CLIENT_RESOURCES("assets"),
    SERVER_DATA("data");

    private final String directory;

    ResourceType(String string) {
        this.directory = string;
    }

    public String getDirectory() {
        return this.directory;
    }
}

