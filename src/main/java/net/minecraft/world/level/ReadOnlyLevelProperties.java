package net.minecraft.world.level;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRuleManager;

public class ReadOnlyLevelProperties extends LevelProperties {
    private final LevelProperties levelProperties;

    public ReadOnlyLevelProperties(LevelProperties var1) {
        this.levelProperties = var1;
    }

    @Override
    public NbtCompound toNbt() {
        return this.levelProperties.toNbt();
    }

    @Override
    public NbtCompound toNbt(NbtCompound var1) {
        return this.levelProperties.toNbt(var1);
    }

    @Override
    public long getSeed() {
        return this.levelProperties.getSeed();
    }

    @Override
    public int getSpawnX() {
        return this.levelProperties.getSpawnX();
    }

    @Override
    public int getSpawnY() {
        return this.levelProperties.getSpawnY();
    }

    @Override
    public int getSpawnZ() {
        return this.levelProperties.getSpawnZ();
    }

    @Override
    public long getTime() {
        return this.levelProperties.getTime();
    }

    @Override
    public long getTimeOfDay() {
        return this.levelProperties.getTimeOfDay();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public long getSizeOnDisk() {
        return this.levelProperties.getSizeOnDisk();
    }

    @Override
    public NbtCompound getNbt() {
        return this.levelProperties.getNbt();
    }

    @Override
    public String getLevelName() {
        return this.levelProperties.getLevelName();
    }

    @Override
    public int getVersion() {
        return this.levelProperties.getVersion();
    }

    @Override
    public boolean isThundering() {
        return this.levelProperties.isThundering();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public long getLastPlayed() {
        return this.levelProperties.getLastPlayed();
    }

    @Override
    public int getThunderTime() {
        return this.levelProperties.getThunderTime();
    }

    @Override
    public boolean isRaining() {
        return this.levelProperties.isRaining();
    }

    @Override
    public int getRainTime() {
        return this.levelProperties.getRainTime();
    }

    @Override
    public GameMode getGamemode() {
        return this.levelProperties.getGamemode();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setSpawnX(int var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setSpawnY(int var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setSpawnZ(int var1) {
    }

    @Override
    public void setTime(long var1) {
    }

    @Override
    public void setDayTime(long var1) {
    }

    @Override
    public void setSpawnPos(BlockPos var1) {
    }

    @Override
    public void setLevelName(String var1) {
    }

    @Override
    public void setVersion(int var1) {
    }

    @Override
    public void setThundering(boolean var1) {
    }

    @Override
    public void setThunderTime(int var1) {
    }

    @Override
    public void setRaining(boolean var1) {
    }

    @Override
    public void setRainTime(int var1) {
    }

    @Override
    public boolean hasStructures() {
        return this.levelProperties.hasStructures();
    }

    @Override
    public boolean isHardcore() {
        return this.levelProperties.isHardcore();
    }

    @Override
    public LevelGeneratorType getGeneratorType() {
        return this.levelProperties.getGeneratorType();
    }

    @Override
    public void setLevelGeneratorType(LevelGeneratorType var1) {
    }

    @Override
    public boolean areCheatsEnabled() {
        return this.levelProperties.areCheatsEnabled();
    }

    @Override
    public void setCheats(boolean var1) {
    }

    @Override
    public boolean isInitialized() {
        return this.levelProperties.isInitialized();
    }

    @Override
    public void setInitialized(boolean var1) {
    }

    @Override
    public GameRuleManager getGamerules() {
        return this.levelProperties.getGamerules();
    }

    @Override
    public Difficulty getDifficulty() {
        return this.levelProperties.getDifficulty();
    }

    @Override
    public void setDifficulty(Difficulty var1) {
    }

    @Override
    public boolean isDifficultyLocked() {
        return this.levelProperties.isDifficultyLocked();
    }

    @Override
    public void setDifficultyLocked(boolean var1) {
    }
}

