package net.minecraft.world.level.storage;

import com.mojang.serialization.Lifecycle;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.WorldGenSettings;

public interface WorldData {
    DataPackConfig getDataPackConfig();

    void setDataPackConfig(DataPackConfig codec);

    boolean wasModded();

    Set<String> getKnownServerBrands();

    void setModdedInfo(String name, boolean isModded);

    default void fillCrashReportCategory(CrashReportCategory crashReportCategory) {
        crashReportCategory.setDetail("Known server brands", () -> String.join(", ", this.getKnownServerBrands()));
        crashReportCategory.setDetail("Level was modded", () -> Boolean.toString(this.wasModded()));
        crashReportCategory.setDetail("Level storage version", () -> {
            int i = this.getVersion();
            return String.format("0x%05X - %s", i, this.getStorageVersionName(i));
        });
    }

    default String getStorageVersionName(int storageVersionId) {
        switch (storageVersionId) {
            case 19132:
                return "McRegion";
            case 19133:
                return "Anvil";
            default:
                return "Unknown?";
        }
    }

    @Nullable
    CompoundTag getCustomBossEvents();

    void setCustomBossEvents(@Nullable CompoundTag nbt);

    ServerLevelData overworldData();

    @Environment(EnvType.CLIENT)
    LevelSettings getLevelSettings();

    CompoundTag createTag(RegistryAccess registries, @Nullable CompoundTag hostPlayerNBT);

    /**
     * Returns true if hardcore mode is enabled, otherwise false
     */
    boolean isHardcore();

    int getVersion();

    /**
     * Get current world name
     */
    String getLevelName();

    /**
     * Gets the GameType.
     */
    GameType getGameType();

    void setGameType(GameType type);

    /**
     * Returns true if commands are allowed on this World.
     */
    boolean getAllowCommands();

    Difficulty getDifficulty();

    void setDifficulty(Difficulty difficulty);

    boolean isDifficultyLocked();

    void setDifficultyLocked(boolean locked);

    /**
     * Gets the GameRules class Instance.
     */
    GameRules getGameRules();

    CompoundTag getLoadedPlayerTag();

    CompoundTag endDragonFightData();

    void setEndDragonFightData(CompoundTag nbt);

    WorldGenSettings worldGenSettings();

    @Environment(EnvType.CLIENT)
    Lifecycle worldGenSettingsLifecycle();
}

