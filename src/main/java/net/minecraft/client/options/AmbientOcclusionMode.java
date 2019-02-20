package net.minecraft.client.options;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public enum AmbientOcclusionMode {
    OFF(0, "options.ao.off"),
    MIN(1, "options.ao.min"),
    MAX(2, "options.ao.max");

    private static final AmbientOcclusionMode[] BY_ID = Arrays.stream(values())
        .sorted(Comparator.comparingInt(AmbientOcclusionMode::getId))
        .toArray(AmbientOcclusionMode[]::new);
    private final int id;
    private final String key;

    AmbientOcclusionMode(int i, String string) {
        this.id = i;
        this.key = string;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    public static AmbientOcclusionMode byId(int i) {
        return BY_ID[MathHelper.floorMod(i, BY_ID.length)];
    }
}

