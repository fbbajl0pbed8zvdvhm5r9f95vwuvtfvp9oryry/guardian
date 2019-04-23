package net.minecraft.client.options;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public enum CloudRenderMode {
    OFF(0, "options.off"),
    FAST(1, "options.clouds.fast"),
    FANCY(2, "options.clouds.fancy");

    private static final CloudRenderMode[] RENDER_MODES = Arrays.stream(values())
        .sorted(Comparator.comparingInt(CloudRenderMode::getValue))
        .toArray(CloudRenderMode[]::new);
    private final int value;
    private final String translationKey;

    CloudRenderMode(int i, String string) {
        this.value = i;
        this.translationKey = string;
    }

    public int getValue() {
        return this.value;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public static CloudRenderMode getOption(int i) {
        return RENDER_MODES[MathHelper.floorMod(i, RENDER_MODES.length)];
    }
}

