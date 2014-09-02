package net.minecraft.world.level.storage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class LevelSummary implements Comparable {
    private final String fileName;
    private final String displayName;
    private final long lastPlayed;
    private final long sizeOnDisk;
    private final boolean requiresConversion;
    private final GameMode field_259;
    private final boolean hardcore;
    private final boolean cheats;

    public LevelSummary(String var1, String var2, long var3, long var5, GameMode var7, boolean var8, boolean var9, boolean var10) {
        this.fileName = var1;
        this.displayName = var2;
        this.lastPlayed = var3;
        this.sizeOnDisk = var5;
        this.field_259 = var7;
        this.requiresConversion = var8;
        this.hardcore = var9;
        this.cheats = var10;
    }

    public String getFileName() {
        return this.fileName;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public long getSizeOnDisk() {
        return this.sizeOnDisk;
    }

    public boolean requiresConversion() {
        return this.requiresConversion;
    }

    public long getLastPlayed() {
        return this.lastPlayed;
    }

    public int compareTo(LevelSummary var1) {
        if (this.lastPlayed < var1.lastPlayed) {
            return 1;
        } else {
            return this.lastPlayed > var1.lastPlayed ? -1 : this.fileName.compareTo(var1.fileName);
        }
    }

    public GameMode method_261() {
        return this.field_259;
    }

    public boolean isHardcore() {
        return this.hardcore;
    }

    public boolean cheatsEnabled() {
        return this.cheats;
    }
}

