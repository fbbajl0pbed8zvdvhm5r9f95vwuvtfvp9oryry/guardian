package net.minecraft.server.world;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_14861339;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldData;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.WorldGeneratorType;

public class ReadOnlyWorldData extends WorldData {
    private final WorldData properties;

    public ReadOnlyWorldData(WorldData worldData) {
        this.properties = worldData;
    }

    @Override
    public NbtCompound toNbt(@Nullable NbtCompound nbtCompound) {
        return this.properties.toNbt(nbtCompound);
    }

    @Override
    public long getSeed() {
        return this.properties.getSeed();
    }

    @Override
    public int getSpawnX() {
        return this.properties.getSpawnX();
    }

    @Override
    public int getSpawnY() {
        return this.properties.getSpawnY();
    }

    @Override
    public int getSpawnZ() {
        return this.properties.getSpawnZ();
    }

    @Override
    public long getTime() {
        return this.properties.getTime();
    }

    @Override
    public long getTimeOfDay() {
        return this.properties.getTimeOfDay();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public long getSizeOnDisk() {
        return this.properties.getSizeOnDisk();
    }

    @Override
    public NbtCompound getPlayerData() {
        return this.properties.getPlayerData();
    }

    @Override
    public String getName() {
        return this.properties.getName();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDimension() {
        return this.properties.getDimension();
    }

    @Override
    public int getVersion() {
        return this.properties.getVersion();
    }

    @Override
    public boolean isThundering() {
        return this.properties.isThundering();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public long getLastPlayed() {
        return this.properties.getLastPlayed();
    }

    @Override
    public int getThunderTime() {
        return this.properties.getThunderTime();
    }

    @Override
    public boolean isRaining() {
        return this.properties.isRaining();
    }

    @Override
    public int getRainTime() {
        return this.properties.getRainTime();
    }

    @Override
    public GameMode getDefaultGameMode() {
        return this.properties.getDefaultGameMode();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setSpawnX(int i) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setSpawnY(int i) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setSpawnZ(int i) {
    }

    @Override
    public void setTime(long l) {
    }

    @Override
    public void setTimeOfDay(long l) {
    }

    @Override
    public void setSpawnPoint(BlockPos blockPos) {
    }

    @Override
    public void setName(String string) {
    }

    @Override
    public void setVersion(int i) {
    }

    @Override
    public void setThundering(boolean bl) {
    }

    @Override
    public void setThunderTime(int i) {
    }

    @Override
    public void setRaining(boolean bl) {
    }

    @Override
    public void setRainTime(int i) {
    }

    @Override
    public boolean allowStructures() {
        return this.properties.allowStructures();
    }

    @Override
    public boolean isHardcore() {
        return this.properties.isHardcore();
    }

    @Override
    public WorldGeneratorType getGeneratorType() {
        return this.properties.getGeneratorType();
    }

    @Override
    public void setGeneratorType(WorldGeneratorType worldGeneratorType) {
    }

    @Override
    public boolean allowCommands() {
        return this.properties.allowCommands();
    }

    @Override
    public void setAllowCommands(boolean bl) {
    }

    @Override
    public boolean isInitialized() {
        return this.properties.isInitialized();
    }

    @Override
    public void setInitialized(boolean bl) {
    }

    @Override
    public GameRules getGameRules() {
        return this.properties.getGameRules();
    }

    @Override
    public Difficulty getDifficulty() {
        return this.properties.getDifficulty();
    }

    @Override
    public void setDifficulty(Difficulty difficulty) {
    }

    @Override
    public boolean isDifficultyLocked() {
        return this.properties.isDifficultyLocked();
    }

    @Override
    public void setDifficultyLocked(boolean bl) {
    }

    @Override
    public C_14861339<MinecraftServer> m_40744918() {
        return this.properties.m_40744918();
    }

    @Override
    public void setDimensionData(DimensionType dimensionType, NbtCompound nbtCompound) {
        this.properties.setDimensionData(dimensionType, nbtCompound);
    }

    @Override
    public NbtCompound getDimensionData(DimensionType dimensionType) {
        return this.properties.getDimensionData(dimensionType);
    }
}

