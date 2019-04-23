package net.minecraft.resource;

public enum ResourceType {
    field_14188("assets"),
    field_14190("data");

    private final String name;

    ResourceType(String string) {
        this.name = string;
    }

    public String getName() {
        return this.name;
    }
}

