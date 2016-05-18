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

    public int getGamemodeId() {
        return this.info.getGameMode().getId();
    }

    public String getSaveName() {
        return this.info.getSaveName();
    }

    public boolean areCheatsEnabled() {
        return this.info.areCheatsEnabled();
    }

    public boolean isHardcore() {
        return this.info.isHardcore();
    }

    public boolean isSameVersion() {
        return this.info.isSameVersion();
    }

    public String getName() {
        return this.info.getName();
    }

    public long getLastPlayed() {
        return this.info.getLastPlayed();
    }

    public int compareTo(WorldSaveInfo worldSaveInfo) {
        return this.info.compareTo(worldSaveInfo);
    }

    public long getSize() {
        return this.info.getSize();
    }

    public int compareTo(RealmsLevelSummary realmsLevelSummary) {
        if (this.info.getLastPlayed() < realmsLevelSummary.getLastPlayed()) {
            return 1;
        } else {
            return this.info.getLastPlayed() > realmsLevelSummary.getLastPlayed() ? -1 : this.info.getSaveName().compareTo(realmsLevelSummary.getSaveName());
        }
    }
}

