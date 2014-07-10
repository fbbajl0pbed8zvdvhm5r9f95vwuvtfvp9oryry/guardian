package net.minecraft.world.storage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public class WorldSaveInfo implements Comparable {
    private final String saveName;
    private final String name;
    private final long lastPlayed;
    private final long size;
    private final boolean sameVersion;
    private final WorldSettings__GameMode gameMode;
    private final boolean hardcore;
    private final boolean cheats;

    public WorldSaveInfo(String var1, String var2, long var3, long var5, WorldSettings__GameMode var7, boolean var8, boolean var9, boolean var10) {
        this.saveName = var1;
        this.name = var2;
        this.lastPlayed = var3;
        this.size = var5;
        this.gameMode = var7;
        this.sameVersion = var8;
        this.hardcore = var9;
        this.cheats = var10;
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

    public int compareTo(WorldSaveInfo var1) {
        if (this.lastPlayed < var1.lastPlayed) {
            return 1;
        } else {
            return this.lastPlayed > var1.lastPlayed ? -1 : this.saveName.compareTo(var1.saveName);
        }
    }

    public WorldSettings__GameMode getGameMode() {
        return this.gameMode;
    }

    public boolean isHardcore() {
        return this.hardcore;
    }

    public boolean areCheatsEnabled() {
        return this.cheats;
    }
}

