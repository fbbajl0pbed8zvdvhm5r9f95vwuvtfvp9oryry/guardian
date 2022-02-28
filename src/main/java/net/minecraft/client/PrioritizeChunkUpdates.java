package net.minecraft.client;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public enum PrioritizeChunkUpdates {
    NONE(0, "options.prioritizeChunkUpdates.none"),
    PLAYER_AFFECTED(1, "options.prioritizeChunkUpdates.byPlayer"),
    NEARBY(2, "options.prioritizeChunkUpdates.nearby");

    private static final PrioritizeChunkUpdates[] BY_ID = Arrays.stream(values())
        .sorted(Comparator.comparingInt(PrioritizeChunkUpdates::getId))
        .toArray(PrioritizeChunkUpdates[]::new);
    private final int id;
    private final String key;

    PrioritizeChunkUpdates(int id, String key) {
        this.id = id;
        this.key = key;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    public static PrioritizeChunkUpdates byId(int id) {
        return BY_ID[Mth.positiveModulo(id, BY_ID.length)];
    }
}

