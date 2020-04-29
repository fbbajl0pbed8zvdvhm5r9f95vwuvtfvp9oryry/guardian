package net.minecraft.world.level.storage;

import com.google.common.hash.Hashing;
import net.minecraft.CrashReportCategory;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelType;
import net.minecraft.world.level.levelgen.ChunkGeneratorProvider;

public interface LevelData {
    long getSeed();

    static long obfuscateSeed(long l) {
        return Hashing.sha256().hashLong(l).asLong();
    }

    int getXSpawn();

    int getYSpawn();

    int getZSpawn();

    long getGameTime();

    long getDayTime();

    boolean isThundering();

    boolean isRaining();

    void setRaining(boolean var1);

    boolean isHardcore();

    LevelType getGeneratorType();

    ChunkGeneratorProvider getGeneratorProvider();

    GameRules getGameRules();

    Difficulty getDifficulty();

    boolean isDifficultyLocked();

    default void fillCrashReportCategory(CrashReportCategory crashReportCategory) {
        crashReportCategory.setDetail("Level seed", () -> {
            return String.valueOf(this.getSeed());
        });
        crashReportCategory.setDetail("Level generator options", () -> {
            return this.getGeneratorProvider().getSettings().toString();
        });
        crashReportCategory.setDetail("Level spawn location", () -> {
            return CrashReportCategory.formatLocation(this.getXSpawn(), this.getYSpawn(), this.getZSpawn());
        });
        crashReportCategory.setDetail("Level time", () -> {
            return String.format("%d game time, %d day time", this.getGameTime(), this.getDayTime());
        });
    }
}

