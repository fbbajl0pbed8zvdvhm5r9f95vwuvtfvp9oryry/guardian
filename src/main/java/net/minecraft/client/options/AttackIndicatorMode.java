package net.minecraft.client.options;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public enum AttackIndicatorMode {
    OFF(0, "options.off"),
    CROSSHAIR(1, "options.attack.crosshair"),
    HOTBAR(2, "options.attack.hotbar");

    private static final AttackIndicatorMode[] BY_ID = Arrays.stream(values())
        .sorted(Comparator.comparingInt(AttackIndicatorMode::getId))
        .toArray(AttackIndicatorMode[]::new);
    private final int id;
    private final String key;

    AttackIndicatorMode(int i, String string) {
        this.id = i;
        this.key = string;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    public static AttackIndicatorMode byId(int i) {
        return BY_ID[MathHelper.floorMod(i, BY_ID.length)];
    }
}

