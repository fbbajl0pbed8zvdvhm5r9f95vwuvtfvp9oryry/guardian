package net.minecraft.client.options;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public enum ParticlesOption {
    ALL(0, "options.particles.all"),
    DECREASED(1, "options.particles.decreased"),
    MINIMAL(2, "options.particles.minimal");

    private static final ParticlesOption[] VALUES = Arrays.stream(values())
        .sorted(Comparator.comparingInt(ParticlesOption::getId))
        .toArray(ParticlesOption[]::new);
    private final int id;
    private final String translationKey;

    ParticlesOption(int i, String string) {
        this.id = i;
        this.translationKey = string;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public int getId() {
        return this.id;
    }

    public static ParticlesOption byId(int i) {
        return VALUES[MathHelper.floorMod(i, VALUES.length)];
    }
}

