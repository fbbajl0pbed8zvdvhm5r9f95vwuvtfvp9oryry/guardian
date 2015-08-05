package net.minecraft.world.storage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.locale.I18n;
import net.minecraft.text.StringUtils;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;

@Environment(EnvType.CLIENT)
public class WorldSaveInfo implements Comparable<WorldSaveInfo> {
    private final String saveName;
    private final String name;
    private final long lastPlayed;
    private final long size;
    private final boolean sameVersion;
    private final WorldSettings.GameMode gameMode;
    private final boolean hardcore;
    private final boolean cheats;
    private final String versionName;
    private final int versionId;
    private final boolean versionSnapshot;

    public WorldSaveInfo(WorldData worldData, String string, String string2, long l, boolean bl) {
        this.saveName = string;
        this.name = string2;
        this.lastPlayed = worldData.getLastPlayed();
        this.size = l;
        this.gameMode = worldData.getDefaultGamemode();
        this.sameVersion = bl;
        this.hardcore = worldData.isHardcore();
        this.cheats = worldData.allowCommands();
        this.versionName = worldData.getVersionName();
        this.versionId = worldData.getVersionId();
        this.versionSnapshot = worldData.isVersionSnapshot();
    }

    public String getSaveName() {
        return this.saveName;
    }

    public String getName() {
        return this.name;
    }

    public long getSize() {
        return this.size;
    }

    public boolean isSameVersion() {
        return this.sameVersion;
    }

    public long getLastPlayed() {
        return this.lastPlayed;
    }

    public int compareTo(WorldSaveInfo worldSaveInfo) {
        if (this.lastPlayed < worldSaveInfo.lastPlayed) {
            return 1;
        } else {
            return this.lastPlayed > worldSaveInfo.lastPlayed ? -1 : this.saveName.compareTo(worldSaveInfo.saveName);
        }
    }

    public WorldSettings.GameMode getGameMode() {
        return this.gameMode;
    }

    public boolean isHardcore() {
        return this.hardcore;
    }

    public boolean areCheatsEnabled() {
        return this.cheats;
    }

    public String getVersionName() {
        return StringUtils.isStringEmpty(this.versionName) ? I18n.translate("selectWorld.versionUnknown") : this.versionName;
    }

    public int m_18550249() {
        return this.versionId;
    }

    public boolean m_76527520() {
        return this.versionSnapshot;
    }

    public boolean markInWorldList() {
        return this.isOutdated() || !this.versionSnapshot;
    }

    public boolean isOutdated() {
        return this.versionId > 100;
    }
}

