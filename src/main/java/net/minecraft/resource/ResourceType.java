package net.minecraft.resource;

public enum ResourceType {
    CLIENT_RESOURCES("assets"),
    SERVER_DATA("data");

    private final String name;

    ResourceType(String string) {
        this.name = string;
    }

    public String getName() {
        return this.name;
    }
}

