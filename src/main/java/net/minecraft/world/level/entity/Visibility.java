package net.minecraft.world.level.entity;

import net.minecraft.server.level.ChunkHolder;

public enum Visibility {
    HIDDEN(false, false),
    TRACKED(true, false),
    TICKING(true, true);

    private final boolean accessible;
    private final boolean ticking;

    Visibility(boolean accessible, boolean ticking) {
        this.accessible = accessible;
        this.ticking = ticking;
    }

    public boolean isTicking() {
        return this.ticking;
    }

    public boolean isAccessible() {
        return this.accessible;
    }

    public static Visibility fromFullChunkStatus(ChunkHolder.FullChunkStatus chunkStatus) {
        if (chunkStatus.isOrAfter(ChunkHolder.FullChunkStatus.ENTITY_TICKING)) {
            return TICKING;
        } else {
            return chunkStatus.isOrAfter(ChunkHolder.FullChunkStatus.BORDER) ? TRACKED : HIDDEN;
        }
    }
}

