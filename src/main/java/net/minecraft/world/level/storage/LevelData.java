package net.minecraft.world.level.storage;

import com.google.common.hash.Hashing;
import java.util.UUID;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelType;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.ChunkGeneratorProvider;
import net.minecraft.world.level.timers.TimerQueue;

public interface LevelData {
    long getSeed();

    static long obfuscateSeed(long l) {
        return Hashing.sha256().hashLong(l).asLong();
    }

    int getXSpawn();

    void setXSpawn(int var1);

    int getYSpawn();

    void setYSpawn(int var1);

    int getZSpawn();

    void setZSpawn(int var1);

    default void setSpawn(BlockPos blockPos) {
        this.setXSpawn(blockPos.getX());
        this.setYSpawn(blockPos.getY());
        this.setZSpawn(blockPos.getZ());
    }

    long getGameTime();

    void setGameTime(long var1);

    long getDayTime();

    void setDayTime(long var1);

    String getLevelName();

    int getClearWeatherTime();

    void setClearWeatherTime(int var1);

    boolean isThundering();

    void setThundering(boolean var1);

    int getThunderTime();

    void setThunderTime(int var1);

    boolean isRaining();

    void setRaining(boolean var1);

    int getRainTime();

    void setRainTime(int var1);

    GameType getGameType();

    boolean shouldGenerateMapFeatures();

    void setGameType(GameType var1);

    boolean isHardcore();

    LevelType getGeneratorType();

    ChunkGeneratorProvider getGeneratorProvider();

    boolean getAllowCommands();

    boolean isInitialized();

    void setInitialized(boolean var1);

    GameRules getGameRules();

    WorldBorder.Settings getWorldBorder();

    void setWorldBorder(WorldBorder.Settings var1);

    Difficulty getDifficulty();

    boolean isDifficultyLocked();

    TimerQueue<MinecraftServer> getScheduledEvents();

    default void fillCrashReportCategory(CrashReportCategory crashReportCategory) {
        crashReportCategory.setDetail("Level name", this::getLevelName);
        crashReportCategory.setDetail("Level seed", () -> {
            return String.valueOf(this.getSeed());
        });
        crashReportCategory.setDetail("Level generator", () -> {
            LevelType levelType = this.getGeneratorProvider().getType();
            return String.format("ID %02d - %s, ver %d. Features enabled: %b", levelType.getId(), levelType.getName(), levelType.getVersion(), this.shouldGenerateMapFeatures());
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
        crashReportCategory.setDetail("Level weather", () -> {
            return String.format("Rain time: %d (now: %b), thunder time: %d (now: %b)", this.getRainTime(), this.isRaining(), this.getThunderTime(), this.isThundering());
        });
        crashReportCategory.setDetail("Level game mode", () -> {
            return String.format("Game mode: %s (ID %d). Hardcore: %b. Cheats: %b", this.getGameType().getName(), this.getGameType().getId(), this.isHardcore(), this.getAllowCommands());
        });
    }

    CompoundTag getDimensionData();

    void setDimensionData(CompoundTag var1);

    int getWanderingTraderSpawnDelay();

    void setWanderingTraderSpawnDelay(int var1);

    int getWanderingTraderSpawnChance();

    void setWanderingTraderSpawnChance(int var1);

    void setWanderingTraderId(UUID var1);
}

