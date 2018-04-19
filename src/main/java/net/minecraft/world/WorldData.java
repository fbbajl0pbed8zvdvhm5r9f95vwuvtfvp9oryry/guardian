package net.minecraft.world;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.WorldGeneratorType;

public class WorldData {
    private String versionName;
    private int versionId;
    private boolean versionSnapshot;
    public static final Difficulty DEFAULT_DIFFICULTY = Difficulty.NORMAL;
    private long seed;
    private WorldGeneratorType generatorType = WorldGeneratorType.DEFAULT;
    private JsonElement generatorOptions = new JsonObject();
    private int spawnX;
    private int spawnY;
    private int spawnZ;
    private long time;
    private long timeOfDay;
    private long lastPlayed;
    private long sizeOnDisk;
    private NbtCompound playerData;
    private int dimension;
    private String name;
    private int version;
    private int clearWeatherTime;
    private boolean raining;
    private int rainTime;
    private boolean thundering;
    private int thunderTime;
    private GameMode defaultGameMode;
    private boolean allowStructures;
    private boolean hardcore;
    private boolean allowCommands;
    private boolean initialized;
    private Difficulty difficulty;
    private boolean difficultyLocked;
    private double borderCenterX;
    private double borderCenterZ;
    private double borderSize = 6.0E7;
    private long borderSizeLerpTime;
    private double borderSizeLerpTarget;
    private double borderSafeZone = 5.0;
    private double borderDamagePerBlock = 0.2;
    private int borderWarningBlocks = 5;
    private int borderWarningTime = 15;
    private Set<String> disabledDataPacks = Sets.newHashSet();
    private Set<String> enabledDataPacks = Sets.newLinkedHashSet();
    private final Map<DimensionType, NbtCompound> dimensionData = Maps.newEnumMap(DimensionType.class);
    private NbtCompound customBossEvents;
    private GameRules gameRules = new GameRules();

    protected WorldData() {
        this.setGeneratorOptions(new JsonObject());
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.LEVEL, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if (nbtCompound.contains("Player", 10)) {
                    nbtCompound.put("Player", dataFixer.run(References.PLAYER, nbtCompound.getCompound("Player"), i));
                }

                return nbtCompound;
            }
        });
    }

    public WorldData(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Version", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Version");
            this.versionName = nbtCompound2.getString("Name");
            this.versionId = nbtCompound2.getInt("Id");
            this.versionSnapshot = nbtCompound2.getBoolean("Snapshot");
        }

        this.seed = nbtCompound.getLong("RandomSeed");
        if (nbtCompound.contains("generatorName", 8)) {
            String string = nbtCompound.getString("generatorName");
            this.generatorType = WorldGeneratorType.byKey(string);
            if (this.generatorType == null) {
                this.generatorType = WorldGeneratorType.DEFAULT;
            } else if (this.generatorType.isVersioned()) {
                int i = 0;
                if (nbtCompound.contains("generatorVersion", 99)) {
                    i = nbtCompound.getInt("generatorVersion");
                }

                this.generatorType = this.generatorType.getTypeForVersion(i);
            }

            if (this.generatorType == WorldGeneratorType.FLAT) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("flat_world_options", nbtCompound.getString("generatorOptions"));
                this.setGeneratorOptions(jsonObject);
            } else if (nbtCompound.contains("generatorOptions", 8)) {
                this.setGeneratorOptions(new JsonParser().parse(nbtCompound.getString("generatorOptions")));
            }
        }

        this.defaultGameMode = GameMode.byId(nbtCompound.getInt("GameType"));
        if (nbtCompound.contains("MapFeatures", 99)) {
            this.allowStructures = nbtCompound.getBoolean("MapFeatures");
        } else {
            this.allowStructures = true;
        }

        this.spawnX = nbtCompound.getInt("SpawnX");
        this.spawnY = nbtCompound.getInt("SpawnY");
        this.spawnZ = nbtCompound.getInt("SpawnZ");
        this.time = nbtCompound.getLong("Time");
        if (nbtCompound.contains("DayTime", 99)) {
            this.timeOfDay = nbtCompound.getLong("DayTime");
        } else {
            this.timeOfDay = this.time;
        }

        this.lastPlayed = nbtCompound.getLong("LastPlayed");
        this.sizeOnDisk = nbtCompound.getLong("SizeOnDisk");
        this.name = nbtCompound.getString("LevelName");
        this.version = nbtCompound.getInt("version");
        this.clearWeatherTime = nbtCompound.getInt("clearWeatherTime");
        this.rainTime = nbtCompound.getInt("rainTime");
        this.raining = nbtCompound.getBoolean("raining");
        this.thunderTime = nbtCompound.getInt("thunderTime");
        this.thundering = nbtCompound.getBoolean("thundering");
        this.hardcore = nbtCompound.getBoolean("hardcore");
        if (nbtCompound.contains("initialized", 99)) {
            this.initialized = nbtCompound.getBoolean("initialized");
        } else {
            this.initialized = true;
        }

        if (nbtCompound.contains("allowCommands", 99)) {
            this.allowCommands = nbtCompound.getBoolean("allowCommands");
        } else {
            this.allowCommands = this.defaultGameMode == GameMode.CREATIVE;
        }

        if (nbtCompound.contains("Player", 10)) {
            this.playerData = nbtCompound.getCompound("Player");
            this.dimension = this.playerData.getInt("Dimension");
        }

        if (nbtCompound.contains("GameRules", 10)) {
            this.gameRules.readNbt(nbtCompound.getCompound("GameRules"));
        }

        if (nbtCompound.contains("Difficulty", 99)) {
            this.difficulty = Difficulty.byId(nbtCompound.getByte("Difficulty"));
        }

        if (nbtCompound.contains("DifficultyLocked", 1)) {
            this.difficultyLocked = nbtCompound.getBoolean("DifficultyLocked");
        }

        if (nbtCompound.contains("BorderCenterX", 99)) {
            this.borderCenterX = nbtCompound.getDouble("BorderCenterX");
        }

        if (nbtCompound.contains("BorderCenterZ", 99)) {
            this.borderCenterZ = nbtCompound.getDouble("BorderCenterZ");
        }

        if (nbtCompound.contains("BorderSize", 99)) {
            this.borderSize = nbtCompound.getDouble("BorderSize");
        }

        if (nbtCompound.contains("BorderSizeLerpTime", 99)) {
            this.borderSizeLerpTime = nbtCompound.getLong("BorderSizeLerpTime");
        }

        if (nbtCompound.contains("BorderSizeLerpTarget", 99)) {
            this.borderSizeLerpTarget = nbtCompound.getDouble("BorderSizeLerpTarget");
        }

        if (nbtCompound.contains("BorderSafeZone", 99)) {
            this.borderSafeZone = nbtCompound.getDouble("BorderSafeZone");
        }

        if (nbtCompound.contains("BorderDamagePerBlock", 99)) {
            this.borderDamagePerBlock = nbtCompound.getDouble("BorderDamagePerBlock");
        }

        if (nbtCompound.contains("BorderWarningBlocks", 99)) {
            this.borderWarningBlocks = nbtCompound.getInt("BorderWarningBlocks");
        }

        if (nbtCompound.contains("BorderWarningTime", 99)) {
            this.borderWarningTime = nbtCompound.getInt("BorderWarningTime");
        }

        if (nbtCompound.contains("DimensionData", 10)) {
            NbtCompound nbtCompound3 = nbtCompound.getCompound("DimensionData");

            for (String string2 : nbtCompound3.getKeys()) {
                this.dimensionData.put(DimensionType.byId(Integer.parseInt(string2)), nbtCompound3.getCompound(string2));
            }
        }

        if (nbtCompound.contains("DataPacks", 10)) {
            NbtCompound nbtCompound4 = nbtCompound.getCompound("DataPacks");
            NbtList nbtList = nbtCompound4.getList("Disabled", 8);

            for (int j = 0; j < nbtList.size(); j++) {
                this.disabledDataPacks.add(nbtList.getString(j));
            }

            NbtList nbtList2 = nbtCompound4.getList("Enabled", 8);

            for (int k = 0; k < nbtList2.size(); k++) {
                this.enabledDataPacks.add(nbtList2.getString(k));
            }
        }

        if (nbtCompound.contains("CustomBossEvents", 10)) {
            this.customBossEvents = nbtCompound.getCompound("CustomBossEvents");
        }
    }

    public WorldData(WorldSettings worldSettings, String string) {
        this.setSettings(worldSettings);
        this.name = string;
        this.difficulty = DEFAULT_DIFFICULTY;
        this.initialized = false;
    }

    public void setSettings(WorldSettings worldSettings) {
        this.seed = worldSettings.getSeed();
        this.defaultGameMode = worldSettings.getGameMode();
        this.allowStructures = worldSettings.allowStructures();
        this.hardcore = worldSettings.isHardcore();
        this.generatorType = worldSettings.getGeneratorType();
        this.setGeneratorOptions(worldSettings.getGeneratorOptions());
        this.allowCommands = worldSettings.allowCommands();
    }

    public WorldData(WorldData worldData) {
        this.seed = worldData.seed;
        this.generatorType = worldData.generatorType;
        this.setGeneratorOptions(worldData.generatorOptions);
        this.defaultGameMode = worldData.defaultGameMode;
        this.allowStructures = worldData.allowStructures;
        this.spawnX = worldData.spawnX;
        this.spawnY = worldData.spawnY;
        this.spawnZ = worldData.spawnZ;
        this.time = worldData.time;
        this.timeOfDay = worldData.timeOfDay;
        this.lastPlayed = worldData.lastPlayed;
        this.sizeOnDisk = worldData.sizeOnDisk;
        this.playerData = worldData.playerData;
        this.dimension = worldData.dimension;
        this.name = worldData.name;
        this.version = worldData.version;
        this.rainTime = worldData.rainTime;
        this.raining = worldData.raining;
        this.thunderTime = worldData.thunderTime;
        this.thundering = worldData.thundering;
        this.hardcore = worldData.hardcore;
        this.allowCommands = worldData.allowCommands;
        this.initialized = worldData.initialized;
        this.gameRules = worldData.gameRules;
        this.difficulty = worldData.difficulty;
        this.difficultyLocked = worldData.difficultyLocked;
        this.borderCenterX = worldData.borderCenterX;
        this.borderCenterZ = worldData.borderCenterZ;
        this.borderSize = worldData.borderSize;
        this.borderSizeLerpTime = worldData.borderSizeLerpTime;
        this.borderSizeLerpTarget = worldData.borderSizeLerpTarget;
        this.borderSafeZone = worldData.borderSafeZone;
        this.borderDamagePerBlock = worldData.borderDamagePerBlock;
        this.borderWarningTime = worldData.borderWarningTime;
        this.borderWarningBlocks = worldData.borderWarningBlocks;
        this.disabledDataPacks = worldData.disabledDataPacks;
        this.enabledDataPacks = worldData.enabledDataPacks;
        this.customBossEvents = worldData.customBossEvents;
    }

    public NbtCompound toNbt(@Nullable NbtCompound nbtCompound) {
        if (nbtCompound == null) {
            nbtCompound = this.playerData;
        }

        NbtCompound nbtCompound2 = new NbtCompound();
        this.writeNbt(nbtCompound2, nbtCompound);
        return nbtCompound2;
    }

    private void writeNbt(NbtCompound nbtCompound, NbtCompound nbtCompound2) {
        NbtCompound nbtCompound3 = new NbtCompound();
        nbtCompound3.putString("Name", "18w16a");
        nbtCompound3.putInt("Id", 1483);
        nbtCompound3.putBoolean("Snapshot", true);
        nbtCompound.put("Version", nbtCompound3);
        nbtCompound.putInt("DataVersion", 1483);
        nbtCompound.putLong("RandomSeed", this.seed);
        nbtCompound.putString("generatorName", this.generatorType.getKey());
        nbtCompound.putInt("generatorVersion", this.generatorType.getVersion());
        if (this.generatorType == WorldGeneratorType.FLAT) {
            nbtCompound.putString("generatorOptions", this.generatorOptions.getAsJsonObject().get("flat_world_options").getAsString());
        } else {
            nbtCompound.putString("generatorOptions", this.generatorOptions.toString());
        }

        nbtCompound.putInt("GameType", this.defaultGameMode.getId());
        nbtCompound.putBoolean("MapFeatures", this.allowStructures);
        nbtCompound.putInt("SpawnX", this.spawnX);
        nbtCompound.putInt("SpawnY", this.spawnY);
        nbtCompound.putInt("SpawnZ", this.spawnZ);
        nbtCompound.putLong("Time", this.time);
        nbtCompound.putLong("DayTime", this.timeOfDay);
        nbtCompound.putLong("SizeOnDisk", this.sizeOnDisk);
        nbtCompound.putLong("LastPlayed", MinecraftServer.getTimeMillis());
        nbtCompound.putString("LevelName", this.name);
        nbtCompound.putInt("version", this.version);
        nbtCompound.putInt("clearWeatherTime", this.clearWeatherTime);
        nbtCompound.putInt("rainTime", this.rainTime);
        nbtCompound.putBoolean("raining", this.raining);
        nbtCompound.putInt("thunderTime", this.thunderTime);
        nbtCompound.putBoolean("thundering", this.thundering);
        nbtCompound.putBoolean("hardcore", this.hardcore);
        nbtCompound.putBoolean("allowCommands", this.allowCommands);
        nbtCompound.putBoolean("initialized", this.initialized);
        nbtCompound.putDouble("BorderCenterX", this.borderCenterX);
        nbtCompound.putDouble("BorderCenterZ", this.borderCenterZ);
        nbtCompound.putDouble("BorderSize", this.borderSize);
        nbtCompound.putLong("BorderSizeLerpTime", this.borderSizeLerpTime);
        nbtCompound.putDouble("BorderSafeZone", this.borderSafeZone);
        nbtCompound.putDouble("BorderDamagePerBlock", this.borderDamagePerBlock);
        nbtCompound.putDouble("BorderSizeLerpTarget", this.borderSizeLerpTarget);
        nbtCompound.putDouble("BorderWarningBlocks", this.borderWarningBlocks);
        nbtCompound.putDouble("BorderWarningTime", this.borderWarningTime);
        if (this.difficulty != null) {
            nbtCompound.putByte("Difficulty", (byte)this.difficulty.getId());
        }

        nbtCompound.putBoolean("DifficultyLocked", this.difficultyLocked);
        nbtCompound.put("GameRules", this.gameRules.toNbt());
        NbtCompound nbtCompound4 = new NbtCompound();

        for (Entry<DimensionType, NbtCompound> entry : this.dimensionData.entrySet()) {
            nbtCompound4.put(String.valueOf(entry.getKey().getId()), entry.getValue());
        }

        nbtCompound.put("DimensionData", nbtCompound4);
        if (nbtCompound2 != null) {
            nbtCompound.put("Player", nbtCompound2);
        }

        NbtCompound nbtCompound5 = new NbtCompound();
        NbtList nbtList = new NbtList();

        for (String string : this.enabledDataPacks) {
            nbtList.addElement(new NbtString(string));
        }

        nbtCompound5.put("Enabled", nbtList);
        NbtList nbtList2 = new NbtList();

        for (String string2 : this.disabledDataPacks) {
            nbtList2.addElement(new NbtString(string2));
        }

        nbtCompound5.put("Disabled", nbtList2);
        nbtCompound.put("DataPacks", nbtCompound5);
        if (this.customBossEvents != null) {
            nbtCompound.put("CustomBossEvents", this.customBossEvents);
        }
    }

    public long getSeed() {
        return this.seed;
    }

    public int getSpawnX() {
        return this.spawnX;
    }

    public int getSpawnY() {
        return this.spawnY;
    }

    public int getSpawnZ() {
        return this.spawnZ;
    }

    public long getTime() {
        return this.time;
    }

    public long getTimeOfDay() {
        return this.timeOfDay;
    }

    @Environment(EnvType.CLIENT)
    public long getSizeOnDisk() {
        return this.sizeOnDisk;
    }

    public NbtCompound getPlayerData() {
        return this.playerData;
    }

    public void setTime(long l) {
        this.time = l;
    }

    @Environment(EnvType.CLIENT)
    public int getDimension() {
        return this.dimension;
    }

    @Environment(EnvType.CLIENT)
    public void setSpawnX(int i) {
        this.spawnX = i;
    }

    @Environment(EnvType.CLIENT)
    public void setSpawnY(int i) {
        this.spawnY = i;
    }

    @Environment(EnvType.CLIENT)
    public void setSpawnZ(int i) {
        this.spawnZ = i;
    }

    public void setTimeOfDay(long l) {
        this.timeOfDay = l;
    }

    public void setSpawnPoint(BlockPos blockPos) {
        this.spawnX = blockPos.getX();
        this.spawnY = blockPos.getY();
        this.spawnZ = blockPos.getZ();
    }

    public String getName() {
        return this.name;
    }

    public void setName(String string) {
        this.name = string;
    }

    public int getVersion() {
        return this.version;
    }

    public void setVersion(int i) {
        this.version = i;
    }

    @Environment(EnvType.CLIENT)
    public long getLastPlayed() {
        return this.lastPlayed;
    }

    public int getClearWeatherTime() {
        return this.clearWeatherTime;
    }

    public void setClearWeatherTime(int i) {
        this.clearWeatherTime = i;
    }

    public boolean isThundering() {
        return this.thundering;
    }

    public void setThundering(boolean bl) {
        this.thundering = bl;
    }

    public int getThunderTime() {
        return this.thunderTime;
    }

    public void setThunderTime(int i) {
        this.thunderTime = i;
    }

    public boolean isRaining() {
        return this.raining;
    }

    public void setRaining(boolean bl) {
        this.raining = bl;
    }

    public int getRainTime() {
        return this.rainTime;
    }

    public void setRainTime(int i) {
        this.rainTime = i;
    }

    public GameMode getDefaultGameMode() {
        return this.defaultGameMode;
    }

    public boolean allowStructures() {
        return this.allowStructures;
    }

    public void setAllowStructures(boolean bl) {
        this.allowStructures = bl;
    }

    public void setDefaultGameMode(GameMode gameMode) {
        this.defaultGameMode = gameMode;
    }

    public boolean isHardcore() {
        return this.hardcore;
    }

    public void setHardcore(boolean bl) {
        this.hardcore = bl;
    }

    public WorldGeneratorType getGeneratorType() {
        return this.generatorType;
    }

    public void setGeneratorType(WorldGeneratorType worldGeneratorType) {
        this.generatorType = worldGeneratorType;
    }

    public JsonElement getGeneratorOptions() {
        return this.generatorOptions;
    }

    public void setGeneratorOptions(JsonElement jsonElement) {
        this.generatorOptions = jsonElement;
    }

    public boolean allowCommands() {
        return this.allowCommands;
    }

    public void setAllowCommands(boolean bl) {
        this.allowCommands = bl;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public void setInitialized(boolean bl) {
        this.initialized = bl;
    }

    public GameRules getGameRules() {
        return this.gameRules;
    }

    public double getBorderCenterX() {
        return this.borderCenterX;
    }

    public double getBorderCenterZ() {
        return this.borderCenterZ;
    }

    public double getBorderSize() {
        return this.borderSize;
    }

    public void setBorderSize(double d) {
        this.borderSize = d;
    }

    public long getBorderSizeLerpTime() {
        return this.borderSizeLerpTime;
    }

    public void setBorderSizeLerpTime(long l) {
        this.borderSizeLerpTime = l;
    }

    public double getBorderSizeLerpTarget() {
        return this.borderSizeLerpTarget;
    }

    public void setBorderSizeLerpTarget(double d) {
        this.borderSizeLerpTarget = d;
    }

    public void setBorderCenterZ(double d) {
        this.borderCenterZ = d;
    }

    public void setBorderCenterX(double d) {
        this.borderCenterX = d;
    }

    public double getBorderSafeZone() {
        return this.borderSafeZone;
    }

    public void setBorderSafeZone(double d) {
        this.borderSafeZone = d;
    }

    public double getBorderDamagePerBlock() {
        return this.borderDamagePerBlock;
    }

    public void setBorderDamagePerBlock(double d) {
        this.borderDamagePerBlock = d;
    }

    public int getBorderWarningBlocks() {
        return this.borderWarningBlocks;
    }

    public int getBorderWarningTime() {
        return this.borderWarningTime;
    }

    public void setBorderWarningBlocks(int i) {
        this.borderWarningBlocks = i;
    }

    public void setBorderWarningTime(int i) {
        this.borderWarningTime = i;
    }

    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public boolean isDifficultyLocked() {
        return this.difficultyLocked;
    }

    public void setDifficultyLocked(boolean bl) {
        this.difficultyLocked = bl;
    }

    public void populateCrashReport(CrashReportCategory crashReportCategory) {
        crashReportCategory.add("Level seed", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return String.valueOf(WorldData.this.getSeed());
            }
        });
        crashReportCategory.add(
            "Level generator",
            new CrashReportDetail<String>() {
                public String call() throws Exception {
                    return String.format(
                        "ID %02d - %s, ver %d. Features enabled: %b",
                        WorldData.this.generatorType.getId(),
                        WorldData.this.generatorType.getKey(),
                        WorldData.this.generatorType.getVersion(),
                        WorldData.this.allowStructures
                    );
                }
            }
        );
        crashReportCategory.add("Level generator options", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return WorldData.this.generatorOptions.toString();
            }
        });
        crashReportCategory.add("Level spawn location", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return CrashReportCategory.formatPosition(WorldData.this.spawnX, WorldData.this.spawnY, WorldData.this.spawnZ);
            }
        });
        crashReportCategory.add("Level time", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return String.format("%d game time, %d day time", WorldData.this.time, WorldData.this.timeOfDay);
            }
        });
        crashReportCategory.add("Level dimension", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return String.valueOf(WorldData.this.dimension);
            }
        });
        crashReportCategory.add("Level storage version", new CrashReportDetail<String>() {
            public String call() throws Exception {
                String string = "Unknown?";

                try {
                    switch (WorldData.this.version) {
                        case 19132:
                            string = "McRegion";
                            break;
                        case 19133:
                            string = "Anvil";
                    }
                } catch (Throwable var3) {
                }

                return String.format("0x%05X - %s", WorldData.this.version, string);
            }
        });
        crashReportCategory.add(
            "Level weather",
            new CrashReportDetail<String>() {
                public String call() throws Exception {
                    return String.format(
                        "Rain time: %d (now: %b), thunder time: %d (now: %b)",
                        WorldData.this.rainTime,
                        WorldData.this.raining,
                        WorldData.this.thunderTime,
                        WorldData.this.thundering
                    );
                }
            }
        );
        crashReportCategory.add(
            "Level game mode",
            new CrashReportDetail<String>() {
                public String call() throws Exception {
                    return String.format(
                        "Game mode: %s (ID %d). Hardcore: %b. Cheats: %b",
                        WorldData.this.defaultGameMode.getKey(),
                        WorldData.this.defaultGameMode.getId(),
                        WorldData.this.hardcore,
                        WorldData.this.allowCommands
                    );
                }
            }
        );
    }

    public NbtCompound getDimensionData(DimensionType dimensionType) {
        NbtCompound nbtCompound = this.dimensionData.get(dimensionType);
        return nbtCompound == null ? new NbtCompound() : nbtCompound;
    }

    public void setDimensionData(DimensionType dimensionType, NbtCompound nbtCompound) {
        this.dimensionData.put(dimensionType, nbtCompound);
    }

    @Environment(EnvType.CLIENT)
    public int getVersionId() {
        return this.versionId;
    }

    @Environment(EnvType.CLIENT)
    public boolean isVersionSnapshot() {
        return this.versionSnapshot;
    }

    @Environment(EnvType.CLIENT)
    public String getVersionName() {
        return this.versionName;
    }

    public Set<String> getDisabledDataPacks() {
        return this.disabledDataPacks;
    }

    public Set<String> getEnabledDataPacks() {
        return this.enabledDataPacks;
    }

    @Nullable
    public NbtCompound getCustomBossEvents() {
        return this.customBossEvents;
    }

    public void setCustomBossEvents(@Nullable NbtCompound nbtCompound) {
        this.customBossEvents = nbtCompound;
    }
}

