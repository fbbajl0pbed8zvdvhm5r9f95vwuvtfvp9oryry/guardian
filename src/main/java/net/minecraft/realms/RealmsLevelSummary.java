package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.storage.WorldSaveInfo;

@Environment(EnvType.CLIENT)
public class RealmsLevelSummary implements Comparable {
    private WorldSaveInfo levelSummary;

    public RealmsLevelSummary(WorldSaveInfo var1) {
        this.levelSummary = var1;
    }

    public int getGameMode() {
        return this.levelSummary.getGameMode().getId();
    }

    public String getLevelId() {
        return this.levelSummary.getSaveName();
    }

    public boolean hasCheats() {
        return this.levelSummary.areCheatsEnabled();
    }

    public boolean isHardcore() {
        return this.levelSummary.isHardcore();
    }

    public boolean isRequiresConversion() {
        return this.levelSummary.isSameVersion();
    }

    public String getLevelName() {
        return this.levelSummary.getName();
    }

    public long getLastPlayed() {
        return this.levelSummary.getLastPlayed();
    }

    public int compareTo(WorldSaveInfo var1) {
        return this.levelSummary.compareTo(var1);
    }

    public long getSizeOnDisk() {
        return this.levelSummary.getSize();
    }

    public int compareTo(RealmsLevelSummary var1) {
        if (this.levelSummary.getLastPlayed() < var1.getLastPlayed()) {
            return 1;
        } else {
            return this.levelSummary.getLastPlayed() > var1.getLastPlayed() ? -1 : this.levelSummary.getSaveName().compareTo(var1.getLevelId());
        }
    }
}

