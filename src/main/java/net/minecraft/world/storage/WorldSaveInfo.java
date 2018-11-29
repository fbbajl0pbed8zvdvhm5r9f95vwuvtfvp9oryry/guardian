package net.minecraft.world.storage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.GameMode;
import net.minecraft.world.WorldData;
import net.minecraft.world.gen.WorldGeneratorType;

@Environment(EnvType.CLIENT)
public class WorldSaveInfo implements Comparable<WorldSaveInfo> {
    private final String saveName;
    private final String name;
    private final long lastPlayed;
    private final long size;
    private final boolean sameVersion;
    private final GameMode gameMode;
    private final boolean hardcore;
    private final boolean cheats;
    private final String versionName;
    private final int versionId;
    private final boolean versionSnapshot;
    private final WorldGeneratorType generatorType;

    public WorldSaveInfo(WorldData worldData, String string, String string2, long l, boolean bl) {
        this.saveName = string;
        this.name = string2;
        this.lastPlayed = worldData.getLastPlayed();
        this.size = l;
        this.gameMode = worldData.getDefaultGameMode();
        this.sameVersion = bl;
        this.hardcore = worldData.isHardcore();
        this.cheats = worldData.allowCommands();
        this.versionName = worldData.getVersionName();
        this.versionId = worldData.getVersionId();
        this.versionSnapshot = worldData.isVersionSnapshot();
        this.generatorType = worldData.getGeneratorType();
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

    public GameMode getGameMode() {
        return this.gameMode;
    }

    public boolean isHardcore() {
        return this.hardcore;
    }

    public boolean areCheatsEnabled() {
        return this.cheats;
    }

    public Text getVersionName() {
        return StringUtils.isStringEmpty(this.versionName) ? new TranslatableText("selectWorld.versionUnknown") : new LiteralText(this.versionName);
    }

    public boolean markInWorldList() {
        return this.isTooNew() || !SharedConstants.m_66841122().isStable() && !this.versionSnapshot || this.isOutdated() || this.isOldCustomizedWorld();
    }

    public boolean isTooNew() {
        return this.versionId > SharedConstants.m_66841122().getWorldVersion();
    }

    public boolean isOldCustomizedWorld() {
        return this.generatorType == WorldGeneratorType.CUSTOMIZED && this.versionId < 1466;
    }

    public boolean isOutdated() {
        return this.versionId < SharedConstants.m_66841122().getWorldVersion();
    }
}

