package net.minecraft.util.profiling.registry;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum MeasurementCategory {
    EVENT_LOOP("eventLoops"),
    MAIL_BOX("mailBoxes");

    private final String name;

    private MeasurementCategory(String string) {
        this.name = string;
    }

    public String getName() {
        return this.name;
    }
}

