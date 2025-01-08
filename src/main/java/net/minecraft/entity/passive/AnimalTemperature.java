package net.minecraft.entity.passive;

/**
 * Represents temperatures associated with {@linkplain net.minecraft.entity.passive.PigVariant pig}
 * and {@linkplain net.minecraft.entity.passive.FrogVariant frog} variants.
 */
public enum AnimalTemperature {
    TEMPERATE("temperate"),
    WARM("warm"),
    COLD("cold");

    private final String name;

    AnimalTemperature(final String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}

