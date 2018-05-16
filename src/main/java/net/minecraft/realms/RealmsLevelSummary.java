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

    public int m_57190648() {
        return this.info.getGameMode().getId();
    }

    public String getSaveName() {
        return this.info.getSaveName();
    }

    public boolean m_80018420() {
        return this.info.areCheatsEnabled();
    }

    public boolean m_02107907() {
        return this.info.isHardcore();
    }

    public boolean m_25573813() {
        return this.info.isSameVersion();
    }

    public String m_01641058() {
        return this.info.getName();
    }

    public long getLastPlayed() {
        return this.info.getLastPlayed();
    }

    public int m_00306862(WorldSaveInfo worldSaveInfo) {
        return this.info.compareTo(worldSaveInfo);
    }

    public long m_38469961() {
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

