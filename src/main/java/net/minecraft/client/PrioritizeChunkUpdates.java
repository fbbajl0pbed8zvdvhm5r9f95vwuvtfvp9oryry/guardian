package net.minecraft.client;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;
import net.minecraft.util.OptionEnum;

@Environment(EnvType.CLIENT)
public enum PrioritizeChunkUpdates implements OptionEnum {
    NONE(0, "options.prioritizeChunkUpdates.none"),
    PLAYER_AFFECTED(1, "options.prioritizeChunkUpdates.byPlayer"),
    NEARBY(2, "options.prioritizeChunkUpdates.nearby");

    private static final PrioritizeChunkUpdates[] BY_ID = Arrays.stream(values())
        .sorted(Comparator.comparingInt(PrioritizeChunkUpdates::getId))
        .toArray(PrioritizeChunkUpdates[]::new);
    private final int id;
    private final String key;

    PrioritizeChunkUpdates(int i, String string) {
        this.id = i;
        this.key = string;
    }

    @Override
    public int getId() {
        return this.id;
    }

    @Override
    public String getKey() {
        return this.key;
    }

    public static PrioritizeChunkUpdates byId(int i) {
        return BY_ID[Mth.positiveModulo(i, BY_ID.length)];
    }
}

