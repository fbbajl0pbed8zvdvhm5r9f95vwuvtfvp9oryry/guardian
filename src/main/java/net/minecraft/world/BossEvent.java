package net.minecraft.world;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

public abstract class BossEvent {
    private final UUID id;
    protected Text name;
    protected float progress;
    protected BossEvent.BossBarColor color;
    protected BossEvent.BossBarOverlay overlay;
    protected boolean hasScreenEffects;
    protected boolean hasMusic;
    protected boolean hasFog;

    public BossEvent(UUID uUID, Text text, BossEvent.BossBarColor bossBarColor, BossEvent.BossBarOverlay bossBarOverlay) {
        this.id = uUID;
        this.name = text;
        this.color = bossBarColor;
        this.overlay = bossBarOverlay;
        this.progress = 1.0F;
    }

    public UUID getId() {
        return this.id;
    }

    public Text getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public void setName(Text text) {
        this.name = text;
    }

    public float getProgress() {
        return this.progress;
    }

    public void setProgress(float f) {
        this.progress = f;
    }

    public BossEvent.BossBarColor getColor() {
        return this.color;
    }

    public BossEvent.BossBarOverlay getOverlay() {
        return this.overlay;
    }

    @Environment(EnvType.CLIENT)
    public void setColor(BossEvent.BossBarColor bossBarColor) {
        this.color = bossBarColor;
    }

    @Environment(EnvType.CLIENT)
    public void setOverlay(BossEvent.BossBarOverlay bossBarOverlay) {
        this.overlay = bossBarOverlay;
    }

    public boolean hasScreenEffects() {
        return this.hasScreenEffects;
    }

    public BossEvent setHasScreenEffects(boolean bl) {
        this.hasScreenEffects = bl;
        return this;
    }

    public boolean hasMusic() {
        return this.hasMusic;
    }

    public BossEvent setHasMusic(boolean bl) {
        this.hasMusic = bl;
        return this;
    }

    public BossEvent setHasFog(boolean bl) {
        this.hasFog = bl;
        return this;
    }

    public boolean hasFog() {
        return this.hasFog;
    }

    public enum BossBarColor {
        PINK,
        BLUE,
        RED,
        GREEN,
        YELLOW,
        PURPLE,
        WHITE;
    }

    public enum BossBarOverlay {
        PROGRESS,
        NOTCHED_6,
        NOTCHED_10,
        NOTCHED_12,
        NOTCHED_20;
    }
}

