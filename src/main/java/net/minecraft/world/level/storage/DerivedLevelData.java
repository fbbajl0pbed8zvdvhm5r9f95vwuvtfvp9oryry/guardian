package net.minecraft.world.level.storage;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.CrashReportCategory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.timers.TimerQueue;

public class DerivedLevelData implements ServerLevelData {
    private final WorldData worldData;
    private final ServerLevelData wrapped;

    public DerivedLevelData(WorldData worldData, ServerLevelData wrapped) {
        this.worldData = worldData;
        this.wrapped = wrapped;
    }

    @Override
    public LevelData.RespawnData getRespawnData() {
        return this.wrapped.getRespawnData();
    }

    @Override
    public long getGameTime() {
        return this.wrapped.getGameTime();
    }

    /**
     * Get current world time
     */
    @Override
    public long getDayTime() {
        return this.wrapped.getDayTime();
    }

    /**
     * Get current world name
     */
    @Override
    public String getLevelName() {
        return this.worldData.getLevelName();
    }

    @Override
    public int getClearWeatherTime() {
        return this.wrapped.getClearWeatherTime();
    }

    @Override
    public void setClearWeatherTime(int time) {
    }

    /**
     * Returns {@code true} if it is thundering, {@code false} otherwise.
     */
    @Override
    public boolean isThundering() {
        return this.wrapped.isThundering();
    }

    /**
     * Returns the number of ticks until next thunderbolt.
     */
    @Override
    public int getThunderTime() {
        return this.wrapped.getThunderTime();
    }

    /**
     * Returns {@code true} if it is raining, {@code false} otherwise.
     */
    @Override
    public boolean isRaining() {
        return this.wrapped.isRaining();
    }

    /**
     * Return the number of ticks until rain.
     */
    @Override
    public int getRainTime() {
        return this.wrapped.getRainTime();
    }

    /**
     * Gets the GameType.
     */
    @Override
    public GameType getGameType() {
        return this.worldData.getGameType();
    }

    @Override
    public void setGameTime(long time) {
    }

    /**
     * Set current world time
     */
    @Override
    public void setDayTime(long time) {
    }

    @Override
    public void setSpawn(LevelData.RespawnData spawn) {
        this.wrapped.setSpawn(spawn);
    }

    /**
     * Sets whether it is thundering or not.
     */
    @Override
    public void setThundering(boolean thundering) {
    }

    /**
     * Defines the number of ticks until next thunderbolt.
     */
    @Override
    public void setThunderTime(int time) {
    }

    /**
     * Sets whether it is raining or not.
     */
    @Override
    public void setRaining(boolean isRaining) {
    }

    /**
     * Sets the number of ticks until rain.
     */
    @Override
    public void setRainTime(int time) {
    }

    @Override
    public void setGameType(GameType type) {
    }

    /**
     * Returns {@code true} if hardcore mode is enabled, otherwise {@code false}.
     */
    @Override
    public boolean isHardcore() {
        return this.worldData.isHardcore();
    }

    @Override
    public boolean isAllowCommands() {
        return this.worldData.isAllowCommands();
    }

    /**
     * Returns {@code true} if the World is initialized.
     */
    @Override
    public boolean isInitialized() {
        return this.wrapped.isInitialized();
    }

    /**
     * Sets the initialization status of the World.
     */
    @Override
    public void setInitialized(boolean initialized) {
    }

    /**
     * Gets the GameRules class Instance.
     */
    @Override
    public GameRules getGameRules() {
        return this.worldData.getGameRules();
    }

    @Override
    public Optional<WorldBorder.Settings> getLegacyWorldBorderSettings() {
        return this.wrapped.getLegacyWorldBorderSettings();
    }

    @Override
    public void setLegacyWorldBorderSettings(Optional<WorldBorder.Settings> legacyWorldBorderSettings) {
    }

    @Override
    public Difficulty getDifficulty() {
        return this.worldData.getDifficulty();
    }

    @Override
    public boolean isDifficultyLocked() {
        return this.worldData.isDifficultyLocked();
    }

    @Override
    public TimerQueue<MinecraftServer> getScheduledEvents() {
        return this.wrapped.getScheduledEvents();
    }

    @Override
    public int getWanderingTraderSpawnDelay() {
        return 0;
    }

    @Override
    public void setWanderingTraderSpawnDelay(int delay) {
    }

    @Override
    public int getWanderingTraderSpawnChance() {
        return 0;
    }

    @Override
    public void setWanderingTraderSpawnChance(int chance) {
    }

    @Override
    public UUID getWanderingTraderId() {
        return null;
    }

    @Override
    public void setWanderingTraderId(UUID id) {
    }

    @Override
    public void fillCrashReportCategory(CrashReportCategory crashReportCategory, LevelHeightAccessor level) {
        crashReportCategory.setDetail("Derived", true);
        this.wrapped.fillCrashReportCategory(crashReportCategory, level);
    }
}

