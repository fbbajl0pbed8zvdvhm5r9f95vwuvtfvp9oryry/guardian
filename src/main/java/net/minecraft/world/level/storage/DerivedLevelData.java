package net.minecraft.world.level.storage;

import java.util.UUID;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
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

    public DerivedLevelData(WorldData worldData, ServerLevelData serverLevelData) {
        this.worldData = worldData;
        this.wrapped = serverLevelData;
    }

    public int getXSpawn() {
        return this.wrapped.getXSpawn();
    }

    public int getYSpawn() {
        return this.wrapped.getYSpawn();
    }

    public int getZSpawn() {
        return this.wrapped.getZSpawn();
    }

    public float getSpawnAngle() {
        return this.wrapped.getSpawnAngle();
    }

    public long getGameTime() {
        return this.wrapped.getGameTime();
    }

    public long getDayTime() {
        return this.wrapped.getDayTime();
    }

    public String getLevelName() {
        return this.worldData.getLevelName();
    }

    public int getClearWeatherTime() {
        return this.wrapped.getClearWeatherTime();
    }

    public void setClearWeatherTime(int i) {
    }

    public boolean isThundering() {
        return this.wrapped.isThundering();
    }

    public int getThunderTime() {
        return this.wrapped.getThunderTime();
    }

    public boolean isRaining() {
        return this.wrapped.isRaining();
    }

    public int getRainTime() {
        return this.wrapped.getRainTime();
    }

    public GameType getGameType() {
        return this.worldData.getGameType();
    }

    public void setXSpawn(int i) {
    }

    public void setYSpawn(int i) {
    }

    public void setZSpawn(int i) {
    }

    public void setSpawnAngle(float f) {
    }

    public void setGameTime(long l) {
    }

    public void setDayTime(long l) {
    }

    public void setSpawn(BlockPos blockPos, float f) {
    }

    public void setThundering(boolean bl) {
    }

    public void setThunderTime(int i) {
    }

    public void setRaining(boolean bl) {
    }

    public void setRainTime(int i) {
    }

    public void setGameType(GameType gameType) {
    }

    public boolean isHardcore() {
        return this.worldData.isHardcore();
    }

    public boolean getAllowCommands() {
        return this.worldData.getAllowCommands();
    }

    public boolean isInitialized() {
        return this.wrapped.isInitialized();
    }

    public void setInitialized(boolean bl) {
    }

    public GameRules getGameRules() {
        return this.worldData.getGameRules();
    }

    public WorldBorder.Settings getWorldBorder() {
        return this.wrapped.getWorldBorder();
    }

    public void setWorldBorder(WorldBorder.Settings settings) {
    }

    public Difficulty getDifficulty() {
        return this.worldData.getDifficulty();
    }

    public boolean isDifficultyLocked() {
        return this.worldData.isDifficultyLocked();
    }

    public TimerQueue<MinecraftServer> getScheduledEvents() {
        return this.wrapped.getScheduledEvents();
    }

    public int getWanderingTraderSpawnDelay() {
        return 0;
    }

    public void setWanderingTraderSpawnDelay(int i) {
    }

    public int getWanderingTraderSpawnChance() {
        return 0;
    }

    public void setWanderingTraderSpawnChance(int i) {
    }

    public UUID getWanderingTraderId() {
        return null;
    }

    public void setWanderingTraderId(UUID uUID) {
    }

    public void fillCrashReportCategory(CrashReportCategory crashReportCategory, LevelHeightAccessor levelHeightAccessor) {
        crashReportCategory.setDetail("Derived", (Object)true);
        this.wrapped.fillCrashReportCategory(crashReportCategory, levelHeightAccessor);
    }
}

