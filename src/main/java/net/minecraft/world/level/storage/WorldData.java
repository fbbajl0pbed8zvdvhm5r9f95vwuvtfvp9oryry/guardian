package net.minecraft.world.level.storage;

import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReportCategory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.WorldGenSettings;

public interface WorldData {
    @Environment(EnvType.CLIENT)
    int getMinecraftVersion();

    @Environment(EnvType.CLIENT)
    boolean isSnapshot();

    @Environment(EnvType.CLIENT)
    String getMinecraftVersionName();

    Set<String> getDisabledDataPacks();

    Set<String> getEnabledDataPacks();

    boolean wasModded();

    Set<String> getKnownServerBrands();

    void setModdedInfo(String var1, boolean var2);

    default void fillCrashReportCategory(CrashReportCategory crashReportCategory) {
        crashReportCategory.setDetail("Known server brands", () -> {
            return String.join(", ", this.getKnownServerBrands());
        });
        crashReportCategory.setDetail("Level was modded", () -> {
            return Boolean.toString(this.wasModded());
        });
        crashReportCategory.setDetail("Level storage version", () -> {
            int i = this.getVersion();
            return String.format("0x%05X - %s", i, this.getStorageVersionName(i));
        });
    }

    default String getStorageVersionName(int i) {
        switch (i) {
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

    void setCustomBossEvents(@Nullable CompoundTag var1);

    ServerLevelData overworldData();

    @Environment(EnvType.CLIENT)
    LevelSettings getLevelSettings();

    CompoundTag createTag(@Nullable CompoundTag var1);

    boolean isHardcore();

    int getVersion();

    String getLevelName();

    GameType getGameType();

    void setGameType(GameType var1);

    @Environment(EnvType.CLIENT)
    long getLastPlayed();

    boolean getAllowCommands();

    Difficulty getDifficulty();

    void setDifficulty(Difficulty var1);

    boolean isDifficultyLocked();

    void setDifficultyLocked(boolean var1);

    GameRules getGameRules();

    CompoundTag getLoadedPlayerTag();

    CompoundTag getDimensionData(DimensionType var1);

    void setDimensionData(DimensionType var1, CompoundTag var2);

    WorldGenSettings worldGenSettings();
}

