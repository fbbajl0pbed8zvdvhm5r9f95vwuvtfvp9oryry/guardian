package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.storage.WorldSaveInfo;

@Environment(EnvType.CLIENT)
public class RealmsLevelSummary implements Comparable {
    private WorldSaveInfo info;

    public RealmsLevelSummary(WorldSaveInfo var1) {
        this.info = var1;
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

    public int compareTo(WorldSaveInfo var1) {
        return this.info.compareTo(var1);
    }

    public long getSize() {
        return this.info.getSize();
    }

    public int compareTo(RealmsLevelSummary var1) {
        if (this.info.getLastPlayed() < var1.getLastPlayed()) {
            return 1;
        } else {
            return this.info.getLastPlayed() > var1.getLastPlayed() ? -1 : this.info.getSaveName().compareTo(var1.getSaveName());
        }
    }
}

