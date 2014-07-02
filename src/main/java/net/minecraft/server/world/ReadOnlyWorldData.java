package net.minecraft.server.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;

public class ReadOnlyWorldData extends WorldData {
    private final WorldData properties;

    public ReadOnlyWorldData(WorldData var1) {
        this.properties = var1;
    }

    @Override
    public NbtCompound toNbt() {
        return this.properties.toNbt();
    }

    @Override
    public NbtCompound toNbt(NbtCompound var1) {
        return this.properties.toNbt(var1);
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
    public WorldSettings__GameMode getDefaultGamemode() {
        return this.properties.getDefaultGamemode();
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
    public void setTimeOfDay(long var1) {
    }

    @Override
    public void setSpawnPoint(BlockPos var1) {
    }

    @Override
    public void setName(String var1) {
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
    public void setGeneratorType(WorldGeneratorType var1) {
    }

    @Override
    public boolean allowCommands() {
        return this.properties.allowCommands();
    }

    @Override
    public void setAllowCommands(boolean var1) {
    }

    @Override
    public boolean isInitialized() {
        return this.properties.isInitialized();
    }

    @Override
    public void setInitialized(boolean var1) {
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
    public void setDifficulty(Difficulty var1) {
    }

    @Override
    public boolean isDifficultyLocked() {
        return this.properties.isDifficultyLocked();
    }

    @Override
    public void setDifficultyLocked(boolean var1) {
    }
}

