package net.minecraft.util.profiling.registry;

public enum MeasurementCategory {
    EVENT_LOOP("eventLoops"),
    MAIL_BOX("mailBoxes");

    private final String name;

    MeasurementCategory(String string) {
        this.name = string;
    }

    public String getName() {
        return this.name;
    }
}

