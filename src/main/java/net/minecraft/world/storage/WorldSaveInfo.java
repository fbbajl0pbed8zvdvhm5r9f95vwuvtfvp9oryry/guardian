package net.minecraft.world.storage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

    public WorldSaveInfo(String string, String string2, long l, long m, WorldSettings.GameMode gameMode, boolean bl, boolean bl2, boolean bl3) {
        this.saveName = string;
        this.name = string2;
        this.lastPlayed = l;
        this.size = m;
        this.gameMode = gameMode;
        this.sameVersion = bl;
        this.hardcore = bl2;
        this.cheats = bl3;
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
}

