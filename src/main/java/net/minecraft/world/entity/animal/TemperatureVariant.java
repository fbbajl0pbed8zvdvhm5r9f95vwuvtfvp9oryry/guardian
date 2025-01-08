package net.minecraft.world.entity.animal;

public enum TemperatureVariant {
    TEMPERATE("temperate"),
    WARM("warm"),
    COLD("cold");

    private final String id;

    TemperatureVariant(final String string) {
        this.id = string;
    }

    public String getId() {
        return this.id;
    }
}

