package net.minecraft.world;

import net.minecraft.util.StringIdentifiable;

public enum MoonPhase implements StringIdentifiable {
    FULL_MOON(0, "full_moon"),
    WANING_GIBBOUS(1, "waning_gibbous"),
    THIRD_QUARTER(2, "third_quarter"),
    WANING_CRESCENT(3, "waning_crescent"),
    NEW_MOON(4, "new_moon"),
    WAXING_CRESCENT(5, "waxing_crescent"),
    FIRST_QUARTER(6, "first_quarter"),
    WAXING_GIBBOUS(7, "waxing_gibbous");

    public static final int COUNT = values().length;
    private final int index;
    private final String name;

    MoonPhase(final int index, final String name) {
        this.index = index;
        this.name = name;
    }

    public int getIndex() {
        return this.index;
    }

    @Override
    public String asString() {
        return this.name;
    }
}

