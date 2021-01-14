package net.minecraft.client;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public enum AmbientOcclusionStatus {
    OFF(0, "options.ao.off"),
    MIN(1, "options.ao.min"),
    MAX(2, "options.ao.max");

    private static final AmbientOcclusionStatus[] BY_ID = Arrays.stream(values())
        .sorted(Comparator.comparingInt(AmbientOcclusionStatus::getId))
        .toArray(AmbientOcclusionStatus[]::new);
    private final int id;
    private final String key;

    AmbientOcclusionStatus(int i, String string) {
        this.id = i;
        this.key = string;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    public static AmbientOcclusionStatus byId(int value) {
        return BY_ID[Mth.positiveModulo(value, BY_ID.length)];
    }
}

