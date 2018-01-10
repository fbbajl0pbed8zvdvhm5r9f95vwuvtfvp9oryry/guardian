package net.minecraft.world.dimension;

import java.util.function.Supplier;

public enum DimensionType {
    OVERWORLD(0, "overworld", "", OverworldDimension::new),
    NETHER(-1, "the_nether", "_nether", NetherDimension::new),
    THE_END(1, "the_end", "_end", TheEndDimension::new);

    private final int id;
    private final String key;
    private final String suffix;
    private final Supplier<? extends Dimension> factory;

    DimensionType(int i, String string, String string2, Supplier<? extends Dimension> supplier) {
        this.id = i;
        this.key = string;
        this.suffix = string2;
        this.factory = supplier;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    public String getSuffix() {
        return this.suffix;
    }

    public Dimension create() {
        return this.factory.get();
    }

    public static DimensionType byId(int i) {
        for (DimensionType dimensionType : values()) {
            if (dimensionType.getId() == i) {
                return dimensionType;
            }
        }

        throw new IllegalArgumentException("Invalid dimension id " + i);
    }

    public static DimensionType byKey(String string) {
        for (DimensionType dimensionType : values()) {
            if (dimensionType.getKey().equals(string)) {
                return dimensionType;
            }
        }

        throw new IllegalArgumentException("Invalid dimension " + string);
    }
}

