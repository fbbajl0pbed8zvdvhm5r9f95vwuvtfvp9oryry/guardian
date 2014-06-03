package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.level.storage.LevelSummary;

@Environment(EnvType.CLIENT)
public class RealmsLevelSummary implements Comparable {
    private LevelSummary levelSummary;

    public RealmsLevelSummary(LevelSummary var1) {
        this.levelSummary = var1;
    }

    public int getGameMode() {
        return this.levelSummary.method_261().getGameModeId();
    }

    public String getLevelId() {
        return this.levelSummary.getFileName();
    }

    public boolean hasCheats() {
        return this.levelSummary.cheatsEnabled();
    }

    public boolean isHardcore() {
        return this.levelSummary.isHardcore();
    }

    public boolean isRequiresConversion() {
        return this.levelSummary.requiresConversion();
    }

    public String getLevelName() {
        return this.levelSummary.getDisplayName();
    }

    public long getLastPlayed() {
        return this.levelSummary.getLastPlayed();
    }

    public int compareTo(LevelSummary var1) {
        return this.levelSummary.compareTo(var1);
    }

    public long getSizeOnDisk() {
        return this.levelSummary.getSizeOnDisk();
    }

    public int compareTo(RealmsLevelSummary var1) {
        if (this.levelSummary.getLastPlayed() < var1.getLastPlayed()) {
            return 1;
        } else {
            return this.levelSummary.getLastPlayed() > var1.getLastPlayed() ? -1 : this.levelSummary.getFileName().compareTo(var1.getLevelId());
        }
    }
}

