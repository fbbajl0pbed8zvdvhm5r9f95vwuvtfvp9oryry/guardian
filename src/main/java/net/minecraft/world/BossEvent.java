package net.minecraft.world;

import java.util.UUID;
import net.minecraft.text.Formatting;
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

    public void setColor(BossEvent.BossBarColor bossBarColor) {
        this.color = bossBarColor;
    }

    public BossEvent.BossBarOverlay getOverlay() {
        return this.overlay;
    }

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
        PINK("pink", Formatting.RED),
        BLUE("blue", Formatting.BLUE),
        RED("red", Formatting.DARK_RED),
        GREEN("green", Formatting.GREEN),
        YELLOW("yellow", Formatting.YELLOW),
        PURPLE("purple", Formatting.DARK_BLUE),
        WHITE("white", Formatting.WHITE);

        private final String id;
        private final Formatting color;

        BossBarColor(String string, Formatting formatting) {
            this.id = string;
            this.color = formatting;
        }

        public Formatting getColor() {
            return this.color;
        }

        public String getId() {
            return this.id;
        }

        public static BossEvent.BossBarColor byId(String string) {
            for (BossEvent.BossBarColor bossBarColor : values()) {
                if (bossBarColor.id.equals(string)) {
                    return bossBarColor;
                }
            }

            return WHITE;
        }
    }

    public enum BossBarOverlay {
        PROGRESS("progress"),
        NOTCHED_6("notched_6"),
        NOTCHED_10("notched_10"),
        NOTCHED_12("notched_12"),
        NOTCHED_20("notched_20");

        private final String id;

        BossBarOverlay(String string) {
            this.id = string;
        }

        public String getId() {
            return this.id;
        }

        public static BossEvent.BossBarOverlay byId(String string) {
            for (BossEvent.BossBarOverlay bossBarOverlay : values()) {
                if (bossBarOverlay.id.equals(string)) {
                    return bossBarOverlay;
                }
            }

            return PROGRESS;
        }
    }
}

