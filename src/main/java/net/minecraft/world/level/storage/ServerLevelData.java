package net.minecraft.world.level.storage;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.CrashReportCategory;
import net.minecraft.server.TheGame;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.mines.SpecialMine;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.level.timers.TimerQueue;

public interface ServerLevelData extends WritableLevelData {
    String getLevelName();

    void setThundering(boolean bl);

    int getRainTime();

    void setRainTime(int i);

    void setThunderTime(int i);

    int getThunderTime();

    @Override
    default void fillCrashReportCategory(CrashReportCategory crashReportCategory, LevelHeightAccessor levelHeightAccessor) {
        WritableLevelData.super.fillCrashReportCategory(crashReportCategory, levelHeightAccessor);
        crashReportCategory.setDetail("Level name", this::getLevelName);
        crashReportCategory.setDetail(
            "Level game mode",
            () -> String.format(
                Locale.ROOT,
                "Game mode: %s (ID %d). Hardcore: %b. Commands: %b",
                this.getGameType().getName(),
                this.getGameType().getId(),
                this.isHardcore(),
                this.isAllowCommands()
            )
        );
        crashReportCategory.setDetail(
            "Level weather",
            () -> String.format(
                Locale.ROOT,
                "Rain time: %d (now: %b), thunder time: %d (now: %b)",
                this.getRainTime(),
                this.isRaining(),
                this.getThunderTime(),
                this.isThundering()
            )
        );
    }

    int getClearWeatherTime();

    void setClearWeatherTime(int i);

    int getWanderingTraderSpawnDelay();

    void setWanderingTraderSpawnDelay(int i);

    int getWanderingTraderSpawnChance();

    void setWanderingTraderSpawnChance(int i);

    @Nullable
    UUID getWanderingTraderId();

    void setWanderingTraderId(UUID uUID);

    GameType getGameType();

    void setWorldBorder(WorldBorder.Settings settings);

    WorldBorder.Settings getWorldBorder();

    boolean isInitialized();

    void setInitialized(boolean bl);

    boolean isAllowCommands();

    void setGameType(GameType gameType);

    void unlockEffect(WorldEffect worldEffect);

    boolean isEffectUnlocked(WorldEffect worldEffect);

    boolean isSpecialMineUnlocked(SpecialMine specialMine);

    void unlockSpecialMine(SpecialMine specialMine);

    void mineCompleted(Optional<SpecialMine> optional, boolean bl);

    Optional<SpecialMine> getNextSpecialMine(RandomSource randomSource);

    int getMineCrafterLevel();

    int getMineCrafterExp();

    void addExperienceToMineCrafter(int i);

    TimerQueue<TheGame> getScheduledEvents();

    void setGameTime(long l);

    void setDayTime(long l);

    GameRules getGameRules();

    int getLevelCount();

    int incrementAndGetLevelCount();
}

