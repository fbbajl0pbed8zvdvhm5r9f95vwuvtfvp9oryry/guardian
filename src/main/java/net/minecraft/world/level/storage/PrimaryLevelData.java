package net.minecraft.world.level.storage;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.CrashReportCategory;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.timers.TimerCallbacks;
import net.minecraft.world.level.timers.TimerQueue;
import org.slf4j.Logger;

public class PrimaryLevelData implements ServerLevelData, WorldData {
    private static final Logger LOGGER = LogUtils.getLogger();
    protected static final String PLAYER = "Player";
    protected static final String WORLD_GEN_SETTINGS = "WorldGenSettings";
    private LevelSettings settings;
    private final WorldOptions worldOptions;
    private final SpecialWorldProperty specialWorldProperty;
    private final Lifecycle worldGenSettingsLifecycle;
    private int xSpawn;
    private int ySpawn;
    private int zSpawn;
    private float spawnAngle;
    private long gameTime;
    private long dayTime;
    @Nullable
    private final DataFixer fixerUpper;
    private final int playerDataVersion;
    private boolean upgradedPlayerTag;
    @Nullable
    private CompoundTag loadedPlayerTag;
    private final int version;
    private int clearWeatherTime;
    private boolean raining;
    private int rainTime;
    private boolean thundering;
    private int thunderTime;
    private boolean initialized;
    private boolean difficultyLocked;
    private WorldBorder.Settings worldBorder;
    private EndDragonFight.Data endDragonFightData;
    @Nullable
    private CompoundTag customBossEvents;
    private int wanderingTraderSpawnDelay;
    private int wanderingTraderSpawnChance;
    @Nullable
    private UUID wanderingTraderId;
    private final Set<String> knownServerBrands;
    private boolean wasModded;
    private final Set<String> removedFeatureFlags;
    private final TimerQueue<MinecraftServer> scheduledEvents;

    private PrimaryLevelData(@Nullable DataFixer dataFixer, int i, @Nullable CompoundTag compoundTag, boolean bl, int j, int k, int l, float f, long m, long n, int o, int p, int q, boolean bl2, int r, boolean bl3, boolean bl4, boolean bl5, WorldBorder.Settings settings, int s, int t, @Nullable UUID uUID, Set<String> set, Set<String> set2, TimerQueue<MinecraftServer> timerQueue, @Nullable CompoundTag compoundTag2, EndDragonFight.Data data, LevelSettings levelSettings, WorldOptions worldOptions, SpecialWorldProperty specialWorldProperty, Lifecycle lifecycle) {
        this.fixerUpper = dataFixer;
        this.wasModded = bl;
        this.xSpawn = j;
        this.ySpawn = k;
        this.zSpawn = l;
        this.spawnAngle = f;
        this.gameTime = m;
        this.dayTime = n;
        this.version = o;
        this.clearWeatherTime = p;
        this.rainTime = q;
        this.raining = bl2;
        this.thunderTime = r;
        this.thundering = bl3;
        this.initialized = bl4;
        this.difficultyLocked = bl5;
        this.worldBorder = settings;
        this.wanderingTraderSpawnDelay = s;
        this.wanderingTraderSpawnChance = t;
        this.wanderingTraderId = uUID;
        this.knownServerBrands = set;
        this.removedFeatureFlags = set2;
        this.loadedPlayerTag = compoundTag;
        this.playerDataVersion = i;
        this.scheduledEvents = timerQueue;
        this.customBossEvents = compoundTag2;
        this.endDragonFightData = data;
        this.settings = levelSettings;
        this.worldOptions = worldOptions;
        this.specialWorldProperty = specialWorldProperty;
        this.worldGenSettingsLifecycle = lifecycle;
    }

    public PrimaryLevelData(LevelSettings levelSettings, WorldOptions worldOptions, SpecialWorldProperty specialWorldProperty, Lifecycle lifecycle) {
        this((DataFixer)null, SharedConstants.getCurrentVersion().getDataVersion().getVersion(), (CompoundTag)null, false, 0, 0, 0, 0.0F, 0L, 0L, 19133, 0, 0, false, 0, false, false, false, WorldBorder.DEFAULT_SETTINGS, 0, 0, (UUID)null, Sets.newLinkedHashSet(), new HashSet(), new TimerQueue(TimerCallbacks.SERVER_CALLBACKS), (CompoundTag)null, EndDragonFight.Data.DEFAULT, levelSettings.copy(), worldOptions, specialWorldProperty, lifecycle);
    }

    public static <T> PrimaryLevelData parse(Dynamic<T> dynamic, DataFixer dataFixer, int i, @Nullable CompoundTag compoundTag, LevelSettings levelSettings, LevelVersion levelVersion, SpecialWorldProperty specialWorldProperty, WorldOptions worldOptions, Lifecycle lifecycle) {
        long l = dynamic.get("Time").asLong(0L);
        boolean var10005 = dynamic.get("WasModded").asBoolean(false);
        int var10006 = dynamic.get("SpawnX").asInt(0);
        int var10007 = dynamic.get("SpawnY").asInt(0);
        int var10008 = dynamic.get("SpawnZ").asInt(0);
        float var10009 = dynamic.get("SpawnAngle").asFloat(0.0F);
        long var10011 = dynamic.get("DayTime").asLong(l);
        int var10012 = levelVersion.levelDataVersion();
        int var10013 = dynamic.get("clearWeatherTime").asInt(0);
        int var10014 = dynamic.get("rainTime").asInt(0);
        boolean var10015 = dynamic.get("raining").asBoolean(false);
        int var10016 = dynamic.get("thunderTime").asInt(0);
        boolean var10017 = dynamic.get("thundering").asBoolean(false);
        boolean var10018 = dynamic.get("initialized").asBoolean(true);
        boolean var10019 = dynamic.get("DifficultyLocked").asBoolean(false);
        WorldBorder.Settings var10020 = WorldBorder.Settings.read(dynamic, WorldBorder.DEFAULT_SETTINGS);
        int var10021 = dynamic.get("WanderingTraderSpawnDelay").asInt(0);
        int var10022 = dynamic.get("WanderingTraderSpawnChance").asInt(0);
        UUID var10023 = (UUID)dynamic.get("WanderingTraderId").read(UUIDUtil.CODEC).result().orElse((Object)null);
        Set var10024 = (Set)dynamic.get("ServerBrands").asStream().flatMap((dynamicx) -> {
            return dynamicx.asString().result().stream();
        }).collect(Collectors.toCollection(Sets::newLinkedHashSet));
        Set var10025 = (Set)dynamic.get("removed_features").asStream().flatMap((dynamicx) -> {
            return dynamicx.asString().result().stream();
        }).collect(Collectors.toSet());
        TimerQueue var10026 = new TimerQueue(TimerCallbacks.SERVER_CALLBACKS, dynamic.get("ScheduledEvents").asStream());
        CompoundTag var10027 = (CompoundTag)dynamic.get("CustomBossEvents").orElseEmptyMap().getValue();
        DataResult var10028 = dynamic.get("DragonFight").read(EndDragonFight.Data.CODEC);
        Logger var10029 = LOGGER;
        Objects.requireNonNull(var10029);
        return new PrimaryLevelData(dataFixer, i, compoundTag, var10005, var10006, var10007, var10008, var10009, l, var10011, var10012, var10013, var10014, var10015, var10016, var10017, var10018, var10019, var10020, var10021, var10022, var10023, var10024, var10025, var10026, var10027, (EndDragonFight.Data)var10028.resultOrPartial(var10029::error).orElse(EndDragonFight.Data.DEFAULT), levelSettings, worldOptions, specialWorldProperty, lifecycle);
    }

    public CompoundTag createTag(RegistryAccess registryAccess, @Nullable CompoundTag compoundTag) {
        this.updatePlayerTag();
        if (compoundTag == null) {
            compoundTag = this.loadedPlayerTag;
        }

        CompoundTag compoundTag2 = new CompoundTag();
        this.setTagData(registryAccess, compoundTag2, compoundTag);
        return compoundTag2;
    }

    private void setTagData(RegistryAccess registryAccess, CompoundTag compoundTag, @Nullable CompoundTag compoundTag2) {
        compoundTag.put("ServerBrands", stringCollectionToTag(this.knownServerBrands));
        compoundTag.putBoolean("WasModded", this.wasModded);
        if (!this.removedFeatureFlags.isEmpty()) {
            compoundTag.put("removed_features", stringCollectionToTag(this.removedFeatureFlags));
        }

        CompoundTag compoundTag3 = new CompoundTag();
        compoundTag3.putString("Name", SharedConstants.getCurrentVersion().getName());
        compoundTag3.putInt("Id", SharedConstants.getCurrentVersion().getDataVersion().getVersion());
        compoundTag3.putBoolean("Snapshot", !SharedConstants.getCurrentVersion().isStable());
        compoundTag3.putString("Series", SharedConstants.getCurrentVersion().getDataVersion().getSeries());
        compoundTag.put("Version", compoundTag3);
        NbtUtils.addCurrentDataVersion(compoundTag);
        DynamicOps<Tag> dynamicOps = RegistryOps.create(NbtOps.INSTANCE, (HolderLookup.Provider)registryAccess);
        DataResult var10000 = WorldGenSettings.encode(dynamicOps, this.worldOptions, (RegistryAccess)registryAccess);
        Logger var10002 = LOGGER;
        Objects.requireNonNull(var10002);
        var10000.resultOrPartial(Util.prefix("WorldGenSettings: ", var10002::error)).ifPresent((tag) -> {
            compoundTag.put("WorldGenSettings", tag);
        });
        compoundTag.putInt("GameType", this.settings.gameType().getId());
        compoundTag.putInt("SpawnX", this.xSpawn);
        compoundTag.putInt("SpawnY", this.ySpawn);
        compoundTag.putInt("SpawnZ", this.zSpawn);
        compoundTag.putFloat("SpawnAngle", this.spawnAngle);
        compoundTag.putLong("Time", this.gameTime);
        compoundTag.putLong("DayTime", this.dayTime);
        compoundTag.putLong("LastPlayed", Util.getEpochMillis());
        compoundTag.putString("LevelName", this.settings.levelName());
        compoundTag.putInt("version", 19133);
        compoundTag.putInt("clearWeatherTime", this.clearWeatherTime);
        compoundTag.putInt("rainTime", this.rainTime);
        compoundTag.putBoolean("raining", this.raining);
        compoundTag.putInt("thunderTime", this.thunderTime);
        compoundTag.putBoolean("thundering", this.thundering);
        compoundTag.putBoolean("hardcore", this.settings.hardcore());
        compoundTag.putBoolean("allowCommands", this.settings.allowCommands());
        compoundTag.putBoolean("initialized", this.initialized);
        this.worldBorder.write(compoundTag);
        compoundTag.putByte("Difficulty", (byte)this.settings.difficulty().getId());
        compoundTag.putBoolean("DifficultyLocked", this.difficultyLocked);
        compoundTag.put("GameRules", this.settings.gameRules().createTag());
        compoundTag.put("DragonFight", (Tag)Util.getOrThrow(EndDragonFight.Data.CODEC.encodeStart(NbtOps.INSTANCE, this.endDragonFightData), IllegalStateException::new));
        if (compoundTag2 != null) {
            compoundTag.put("Player", compoundTag2);
        }

        DataResult<Tag> dataResult = WorldDataConfiguration.CODEC.encodeStart(NbtOps.INSTANCE, this.settings.getDataConfiguration());
        dataResult.get().ifLeft((tag) -> {
            compoundTag.merge((CompoundTag)tag);
        }).ifRight((partialResult) -> {
            LOGGER.warn((String)"Failed to encode configuration {}", (Object)partialResult.message());
        });
        if (this.customBossEvents != null) {
            compoundTag.put("CustomBossEvents", this.customBossEvents);
        }

        compoundTag.put("ScheduledEvents", this.scheduledEvents.store());
        compoundTag.putInt("WanderingTraderSpawnDelay", this.wanderingTraderSpawnDelay);
        compoundTag.putInt("WanderingTraderSpawnChance", this.wanderingTraderSpawnChance);
        if (this.wanderingTraderId != null) {
            compoundTag.putUUID("WanderingTraderId", this.wanderingTraderId);
        }

    }

    private static ListTag stringCollectionToTag(Set<String> set) {
        ListTag listTag = new ListTag();
        Stream var10000 = set.stream().map(StringTag::valueOf);
        Objects.requireNonNull(listTag);
        var10000.forEach(listTag::add);
        return listTag;
    }

    public int getXSpawn() {
        return this.xSpawn;
    }

    public int getYSpawn() {
        return this.ySpawn;
    }

    public int getZSpawn() {
        return this.zSpawn;
    }

    public float getSpawnAngle() {
        return this.spawnAngle;
    }

    public long getGameTime() {
        return this.gameTime;
    }

    public long getDayTime() {
        return this.dayTime;
    }

    private void updatePlayerTag() {
        if (!this.upgradedPlayerTag && this.loadedPlayerTag != null) {
            if (this.playerDataVersion < SharedConstants.getCurrentVersion().getDataVersion().getVersion()) {
                if (this.fixerUpper == null) {
                    throw (NullPointerException)Util.pauseInIde(new NullPointerException("Fixer Upper not set inside LevelData, and the player tag is not upgraded."));
                }

                this.loadedPlayerTag = DataFixTypes.PLAYER.updateToCurrentVersion(this.fixerUpper, this.loadedPlayerTag, this.playerDataVersion);
            }

            this.upgradedPlayerTag = true;
        }
    }

    public CompoundTag getLoadedPlayerTag() {
        this.updatePlayerTag();
        return this.loadedPlayerTag;
    }

    public void setXSpawn(int i) {
        this.xSpawn = i;
    }

    public void setYSpawn(int i) {
        this.ySpawn = i;
    }

    public void setZSpawn(int i) {
        this.zSpawn = i;
    }

    public void setSpawnAngle(float f) {
        this.spawnAngle = f;
    }

    public void setGameTime(long l) {
        this.gameTime = l;
    }

    public void setDayTime(long l) {
        this.dayTime = l;
    }

    public void setSpawn(BlockPos blockPos, float f) {
        this.xSpawn = blockPos.getX();
        this.ySpawn = blockPos.getY();
        this.zSpawn = blockPos.getZ();
        this.spawnAngle = f;
    }

    public String getLevelName() {
        return this.settings.levelName();
    }

    public int getVersion() {
        return this.version;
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

    public GameType getGameType() {
        return this.settings.gameType();
    }

    public void setGameType(GameType gameType) {
        this.settings = this.settings.withGameType(gameType);
    }

    public boolean isHardcore() {
        return this.settings.hardcore();
    }

    public boolean getAllowCommands() {
        return this.settings.allowCommands();
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public void setInitialized(boolean bl) {
        this.initialized = bl;
    }

    public GameRules getGameRules() {
        return this.settings.gameRules();
    }

    public WorldBorder.Settings getWorldBorder() {
        return this.worldBorder;
    }

    public void setWorldBorder(WorldBorder.Settings settings) {
        this.worldBorder = settings;
    }

    public Difficulty getDifficulty() {
        return this.settings.difficulty();
    }

    public void setDifficulty(Difficulty difficulty) {
        this.settings = this.settings.withDifficulty(difficulty);
    }

    public boolean isDifficultyLocked() {
        return this.difficultyLocked;
    }

    public void setDifficultyLocked(boolean bl) {
        this.difficultyLocked = bl;
    }

    public TimerQueue<MinecraftServer> getScheduledEvents() {
        return this.scheduledEvents;
    }

    public void fillCrashReportCategory(CrashReportCategory crashReportCategory, LevelHeightAccessor levelHeightAccessor) {
        ServerLevelData.super.fillCrashReportCategory(crashReportCategory, levelHeightAccessor);
        WorldData.super.fillCrashReportCategory(crashReportCategory);
    }

    public WorldOptions worldGenOptions() {
        return this.worldOptions;
    }

    public boolean isFlatWorld() {
        return this.specialWorldProperty == PrimaryLevelData.SpecialWorldProperty.FLAT;
    }

    public boolean isDebugWorld() {
        return this.specialWorldProperty == PrimaryLevelData.SpecialWorldProperty.DEBUG;
    }

    public Lifecycle worldGenSettingsLifecycle() {
        return this.worldGenSettingsLifecycle;
    }

    public EndDragonFight.Data endDragonFightData() {
        return this.endDragonFightData;
    }

    public void setEndDragonFightData(EndDragonFight.Data data) {
        this.endDragonFightData = data;
    }

    public WorldDataConfiguration getDataConfiguration() {
        return this.settings.getDataConfiguration();
    }

    public void setDataConfiguration(WorldDataConfiguration worldDataConfiguration) {
        this.settings = this.settings.withDataConfiguration(worldDataConfiguration);
    }

    @Nullable
    public CompoundTag getCustomBossEvents() {
        return this.customBossEvents;
    }

    public void setCustomBossEvents(@Nullable CompoundTag compoundTag) {
        this.customBossEvents = compoundTag;
    }

    public int getWanderingTraderSpawnDelay() {
        return this.wanderingTraderSpawnDelay;
    }

    public void setWanderingTraderSpawnDelay(int i) {
        this.wanderingTraderSpawnDelay = i;
    }

    public int getWanderingTraderSpawnChance() {
        return this.wanderingTraderSpawnChance;
    }

    public void setWanderingTraderSpawnChance(int i) {
        this.wanderingTraderSpawnChance = i;
    }

    @Nullable
    public UUID getWanderingTraderId() {
        return this.wanderingTraderId;
    }

    public void setWanderingTraderId(UUID uUID) {
        this.wanderingTraderId = uUID;
    }

    public void setModdedInfo(String string, boolean bl) {
        this.knownServerBrands.add(string);
        this.wasModded |= bl;
    }

    public boolean wasModded() {
        return this.wasModded;
    }

    public Set<String> getKnownServerBrands() {
        return ImmutableSet.copyOf((Collection)this.knownServerBrands);
    }

    public Set<String> getRemovedFeatureFlags() {
        return Set.copyOf(this.removedFeatureFlags);
    }

    public ServerLevelData overworldData() {
        return this;
    }

    public LevelSettings getLevelSettings() {
        return this.settings.copy();
    }

    /** @deprecated */
    @Deprecated
    public static enum SpecialWorldProperty {
        NONE,
        FLAT,
        DEBUG;
    }
}

