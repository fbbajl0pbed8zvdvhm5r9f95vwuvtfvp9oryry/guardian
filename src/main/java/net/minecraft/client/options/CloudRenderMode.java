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

    private static final CloudRenderMode[] BY_ID = Arrays.stream(values())
        .sorted(Comparator.comparingInt(CloudRenderMode::getId))
        .toArray(CloudRenderMode[]::new);
    private final int id;
    private final String key;

    CloudRenderMode(int i, String string) {
        this.id = i;
        this.key = string;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    public static CloudRenderMode byId(int i) {
        return BY_ID[MathHelper.floorMod(i, BY_ID.length)];
    }
}

