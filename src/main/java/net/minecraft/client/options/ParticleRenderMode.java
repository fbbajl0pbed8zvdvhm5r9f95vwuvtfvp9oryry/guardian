package net.minecraft.client.options;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public enum ParticleRenderMode {
    ALL(0, "options.particles.all"),
    DECREASED(1, "options.particles.decreased"),
    MINIMAL(2, "options.particles.minimal");

    private static final ParticleRenderMode[] BY_ID = Arrays.stream(values())
        .sorted(Comparator.comparingInt(ParticleRenderMode::getId))
        .toArray(ParticleRenderMode[]::new);
    private final int id;
    private final String key;

    ParticleRenderMode(int i, String string) {
        this.id = i;
        this.key = string;
    }

    public String getKey() {
        return this.key;
    }

    public int getId() {
        return this.id;
    }

    public static ParticleRenderMode byId(int i) {
        return BY_ID[MathHelper.floorMod(i, BY_ID.length)];
    }
}

