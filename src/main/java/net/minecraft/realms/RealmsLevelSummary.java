package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.storage.WorldSaveInfo;

@Environment(EnvType.CLIENT)
public class RealmsLevelSummary implements Comparable<RealmsLevelSummary> {
    private final WorldSaveInfo info;

    public RealmsLevelSummary(WorldSaveInfo worldSaveInfo) {
        this.info = worldSaveInfo;
    }

    public String getSaveName() {
        return this.info.getSaveName();
    }

    public long getLastPlayed() {
        return this.info.getLastPlayed();
    }

    public int compareTo(RealmsLevelSummary realmsLevelSummary) {
        if (this.info.getLastPlayed() < realmsLevelSummary.getLastPlayed()) {
            return 1;
        } else {
            return this.info.getLastPlayed() > realmsLevelSummary.getLastPlayed() ? -1 : this.info.getSaveName().compareTo(realmsLevelSummary.getSaveName());
        }
    }
}

