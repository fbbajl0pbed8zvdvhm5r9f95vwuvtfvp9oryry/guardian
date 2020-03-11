package net.minecraft.world.level.storage;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelType;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.ChunkGeneratorProvider;
import net.minecraft.world.level.timers.TimerQueue;

public class DerivedLevelData extends LevelData {
    private final LevelData wrapped;

    public DerivedLevelData(LevelData levelData) {
        this.wrapped = levelData;
    }

    public CompoundTag createTag(@Nullable CompoundTag compoundTag) {
        return this.wrapped.createTag(compoundTag);
    }

    public long getSeed() {
        return this.wrapped.getSeed();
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

    public long getGameTime() {
        return this.wrapped.getGameTime();
    }

    public long getDayTime() {
        return this.wrapped.getDayTime();
    }

    public CompoundTag getLoadedPlayerTag() {
        return this.wrapped.getLoadedPlayerTag();
    }

    public String getLevelName() {
        return this.wrapped.getLevelName();
    }

    public int getVersion() {
        return this.wrapped.getVersion();
    }

    @Environment(EnvType.CLIENT)
    public long getLastPlayed() {
        return this.wrapped.getLastPlayed();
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
        return this.wrapped.getGameType();
    }

    public void setGameTime(long l) {
    }

    @Environment(EnvType.CLIENT)
    public void setXSpawn(int i) {
    }

    @Environment(EnvType.CLIENT)
    public void setYSpawn(int i) {
    }

    @Environment(EnvType.CLIENT)
    public void setZSpawn(int i) {
    }

    public void setDayTime(long l) {
    }

    public void setSpawn(BlockPos blockPos) {
    }

    public void setLevelName(String string) {
    }

    public void setVersion(int i) {
    }

    public void setThundering(boolean bl) {
    }

    public void setThunderTime(int i) {
    }

    public void setRaining(boolean bl) {
    }

    public void setRainTime(int i) {
    }

    public boolean isGenerateMapFeatures() {
        return this.wrapped.isGenerateMapFeatures();
    }

    public boolean isHardcore() {
        return this.wrapped.isHardcore();
    }

    public LevelType getGeneratorType() {
        return this.wrapped.getGeneratorType();
    }

    public void setGeneratorProvider(ChunkGeneratorProvider chunkGeneratorProvider) {
    }

    public boolean getAllowCommands() {
        return this.wrapped.getAllowCommands();
    }

    public void setAllowCommands(boolean bl) {
    }

    public boolean isInitialized() {
        return this.wrapped.isInitialized();
    }

    public void setInitialized(boolean bl) {
    }

    public GameRules getGameRules() {
        return this.wrapped.getGameRules();
    }

    public Difficulty getDifficulty() {
        return this.wrapped.getDifficulty();
    }

    public void setDifficulty(Difficulty difficulty) {
    }

    public boolean isDifficultyLocked() {
        return this.wrapped.isDifficultyLocked();
    }

    public void setDifficultyLocked(boolean bl) {
    }

    public TimerQueue<MinecraftServer> getScheduledEvents() {
        return this.wrapped.getScheduledEvents();
    }

    public void setDimensionData(DimensionType dimensionType, CompoundTag compoundTag) {
        this.wrapped.setDimensionData(dimensionType, compoundTag);
    }

    public CompoundTag getDimensionData(DimensionType dimensionType) {
        return this.wrapped.getDimensionData(dimensionType);
    }

    public void fillCrashReportCategory(CrashReportCategory crashReportCategory) {
        crashReportCategory.setDetail("Derived", (Object)true);
        this.wrapped.fillCrashReportCategory(crashReportCategory);
    }
}

