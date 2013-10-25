package net.minecraft.world.level;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.world.LevelDimensionProvider;
import net.minecraft.util.crash.provider.world.LevelGameModeProvider;
import net.minecraft.util.crash.provider.world.LevelGeneratorOptionsProvider;
import net.minecraft.util.crash.provider.world.LevelGeneratorProvider;
import net.minecraft.util.crash.provider.world.LevelSeedProvider;
import net.minecraft.util.crash.provider.world.LevelSpawnLocationProvider;
import net.minecraft.util.crash.provider.world.LevelStorageVersionProvider;
import net.minecraft.util.crash.provider.world.LevelTimeProvider;
import net.minecraft.util.crash.provider.world.LevelWeatherProvider;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRuleManager;

public class LevelProperties {
    private long seed;
    private LevelGeneratorType levelGeneratorType = LevelGeneratorType.DEFAULT;
    private String generatorOptions = "";
    private int spawnX;
    private int spawnY;
    private int spawnZ;
    private long time;
    private long timeOfDay;
    private long lastPlayed;
    private long sizeOnDisk;
    private NbtCompound playerNbt;
    private int dimension;
    private String levelName;
    private int version;
    private boolean raining;
    private int rainTime;
    private boolean thundering;
    private int thunderTime;
    private GameMode gameMode;
    private boolean structures;
    private boolean hardcore;
    private boolean allowCommands;
    private boolean initialized;
    private GameRuleManager gameRules = new GameRuleManager();

    protected LevelProperties() {
    }

    public LevelProperties(NbtCompound var1) {
        this.seed = var1.getLong("RandomSeed");
        if (var1.contains("generatorName", 8)) {
            String var2 = var1.getString("generatorName");
            this.levelGeneratorType = LevelGeneratorType.getTypeFromName(var2);
            if (this.levelGeneratorType == null) {
                this.levelGeneratorType = LevelGeneratorType.DEFAULT;
            } else if (this.levelGeneratorType.isVersioned()) {
                int var3 = 0;
                if (var1.contains("generatorVersion", 99)) {
                    var3 = var1.getInt("generatorVersion");
                }

                this.levelGeneratorType = this.levelGeneratorType.getTypeForVersion(var3);
            }

            if (var1.contains("generatorOptions", 8)) {
                this.generatorOptions = var1.getString("generatorOptions");
            }
        }

        this.gameMode = GameMode.setGameModeWithId(var1.getInt("GameType"));
        if (var1.contains("MapFeatures", 99)) {
            this.structures = var1.getBoolean("MapFeatures");
        } else {
            this.structures = true;
        }

        this.spawnX = var1.getInt("SpawnX");
        this.spawnY = var1.getInt("SpawnY");
        this.spawnZ = var1.getInt("SpawnZ");
        this.time = var1.getLong("Time");
        if (var1.contains("DayTime", 99)) {
            this.timeOfDay = var1.getLong("DayTime");
        } else {
            this.timeOfDay = this.time;
        }

        this.lastPlayed = var1.getLong("LastPlayed");
        this.sizeOnDisk = var1.getLong("SizeOnDisk");
        this.levelName = var1.getString("LevelName");
        this.version = var1.getInt("version");
        this.rainTime = var1.getInt("rainTime");
        this.raining = var1.getBoolean("raining");
        this.thunderTime = var1.getInt("thunderTime");
        this.thundering = var1.getBoolean("thundering");
        this.hardcore = var1.getBoolean("hardcore");
        if (var1.contains("initialized", 99)) {
            this.initialized = var1.getBoolean("initialized");
        } else {
            this.initialized = true;
        }

        if (var1.contains("allowCommands", 99)) {
            this.allowCommands = var1.getBoolean("allowCommands");
        } else {
            this.allowCommands = this.gameMode == GameMode.CREATIVE;
        }

        if (var1.contains("Player", 10)) {
            this.playerNbt = var1.getCompound("Player");
            this.dimension = this.playerNbt.getInt("Dimension");
        }

        if (var1.contains("GameRules", 10)) {
            this.gameRules.setNbt(var1.getCompound("GameRules"));
        }
    }

    public LevelProperties(LevelInfo var1, String var2) {
        this.seed = var1.getSeed();
        this.gameMode = var1.method_3758();
        this.structures = var1.hasStructures();
        this.levelName = var2;
        this.hardcore = var1.isHardcore();
        this.levelGeneratorType = var1.getGeneratorType();
        this.generatorOptions = var1.getGeneratorOptions();
        this.allowCommands = var1.allowCommands();
        this.initialized = false;
    }

    public LevelProperties(LevelProperties var1) {
        this.seed = var1.seed;
        this.levelGeneratorType = var1.levelGeneratorType;
        this.generatorOptions = var1.generatorOptions;
        this.gameMode = var1.gameMode;
        this.structures = var1.structures;
        this.spawnX = var1.spawnX;
        this.spawnY = var1.spawnY;
        this.spawnZ = var1.spawnZ;
        this.time = var1.time;
        this.timeOfDay = var1.timeOfDay;
        this.lastPlayed = var1.lastPlayed;
        this.sizeOnDisk = var1.sizeOnDisk;
        this.playerNbt = var1.playerNbt;
        this.dimension = var1.dimension;
        this.levelName = var1.levelName;
        this.version = var1.version;
        this.rainTime = var1.rainTime;
        this.raining = var1.raining;
        this.thunderTime = var1.thunderTime;
        this.thundering = var1.thundering;
        this.hardcore = var1.hardcore;
        this.allowCommands = var1.allowCommands;
        this.initialized = var1.initialized;
        this.gameRules = var1.gameRules;
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        this.putNbt(var1, this.playerNbt);
        return var1;
    }

    public NbtCompound toNbt(NbtCompound var1) {
        NbtCompound var2 = new NbtCompound();
        this.putNbt(var2, var1);
        return var2;
    }

    private void putNbt(NbtCompound var1, NbtCompound var2) {
        var1.putLong("RandomSeed", this.seed);
        var1.putString("generatorName", this.levelGeneratorType.getName());
        var1.putInt("generatorVersion", this.levelGeneratorType.getVersion());
        var1.putString("generatorOptions", this.generatorOptions);
        var1.putInt("GameType", this.gameMode.getGameModeId());
        var1.putBoolean("MapFeatures", this.structures);
        var1.putInt("SpawnX", this.spawnX);
        var1.putInt("SpawnY", this.spawnY);
        var1.putInt("SpawnZ", this.spawnZ);
        var1.putLong("Time", this.time);
        var1.putLong("DayTime", this.timeOfDay);
        var1.putLong("SizeOnDisk", this.sizeOnDisk);
        var1.putLong("LastPlayed", MinecraftServer.getTimeMillis());
        var1.putString("LevelName", this.levelName);
        var1.putInt("version", this.version);
        var1.putInt("rainTime", this.rainTime);
        var1.putBoolean("raining", this.raining);
        var1.putInt("thunderTime", this.thunderTime);
        var1.putBoolean("thundering", this.thundering);
        var1.putBoolean("hardcore", this.hardcore);
        var1.putBoolean("allowCommands", this.allowCommands);
        var1.putBoolean("initialized", this.initialized);
        var1.put("GameRules", this.gameRules.getNbt());
        if (var2 != null) {
            var1.put("Player", var2);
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

    public NbtCompound getNbt() {
        return this.playerNbt;
    }

    public int method_225() {
        return this.dimension;
    }

    @Environment(EnvType.CLIENT)
    public void setSpawnX(int var1) {
        this.spawnX = var1;
    }

    @Environment(EnvType.CLIENT)
    public void setSpawnY(int var1) {
        this.spawnY = var1;
    }

    @Environment(EnvType.CLIENT)
    public void setSpawnZ(int var1) {
        this.spawnZ = var1;
    }

    public void setTime(long var1) {
        this.time = var1;
    }

    public void setDayTime(long var1) {
        this.timeOfDay = var1;
    }

    public void setSpawnPos(int var1, int var2, int var3) {
        this.spawnX = var1;
        this.spawnY = var2;
        this.spawnZ = var3;
    }

    public String getLevelName() {
        return this.levelName;
    }

    public void setLevelName(String var1) {
        this.levelName = var1;
    }

    public int getVersion() {
        return this.version;
    }

    public void setVersion(int var1) {
        this.version = var1;
    }

    public boolean isThundering() {
        return this.thundering;
    }

    @Environment(EnvType.CLIENT)
    public long getLastPlayed() {
        return this.lastPlayed;
    }

    public void setThundering(boolean var1) {
        this.thundering = var1;
    }

    public int getThunderTime() {
        return this.thunderTime;
    }

    public void setThunderTime(int var1) {
        this.thunderTime = var1;
    }

    public boolean isRaining() {
        return this.raining;
    }

    public void setRaining(boolean var1) {
        this.raining = var1;
    }

    public int getRainTime() {
        return this.rainTime;
    }

    public void setRainTime(int var1) {
        this.rainTime = var1;
    }

    public GameMode getGamemode() {
        return this.gameMode;
    }

    public boolean hasStructures() {
        return this.structures;
    }

    public void getGameMode(GameMode var1) {
        this.gameMode = var1;
    }

    public boolean isHardcore() {
        return this.hardcore;
    }

    public LevelGeneratorType getGeneratorType() {
        return this.levelGeneratorType;
    }

    public void setLevelGeneratorType(LevelGeneratorType var1) {
        this.levelGeneratorType = var1;
    }

    public String getGeneratorOptions() {
        return this.generatorOptions;
    }

    public boolean areCheatsEnabled() {
        return this.allowCommands;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public void setInitialized(boolean var1) {
        this.initialized = var1;
    }

    public GameRuleManager getGamerules() {
        return this.gameRules;
    }

    public void addToCrashReport(CrashReportSection var1) {
        var1.add("Level seed", new LevelSeedProvider(this));
        var1.add("Level generator", new LevelGeneratorProvider(this));
        var1.add("Level generator options", new LevelGeneratorOptionsProvider(this));
        var1.add("Level spawn location", new LevelSpawnLocationProvider(this));
        var1.add("Level time", new LevelTimeProvider(this));
        var1.add("Level dimension", new LevelDimensionProvider(this));
        var1.add("Level storage version", new LevelStorageVersionProvider(this));
        var1.add("Level weather", new LevelWeatherProvider(this));
        var1.add("Level game mode", new LevelGameModeProvider(this));
    }
}

