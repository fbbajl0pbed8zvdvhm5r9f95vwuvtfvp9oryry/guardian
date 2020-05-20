package net.minecraft.world.level.storage;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReportCategory;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SerializableUUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.timers.TimerCallbacks;
import net.minecraft.world.level.timers.TimerQueue;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PrimaryLevelData implements ServerLevelData, WorldData {
    private static final Logger LOGGER = LogManager.getLogger();
    private LevelSettings settings;
    private int xSpawn;
    private int ySpawn;
    private int zSpawn;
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
    private final Set<String> disabledDataPacks;
    private final Set<String> enabledDataPacks;
    private CompoundTag endDragonFightData;
    @Nullable
    private CompoundTag customBossEvents;
    private int wanderingTraderSpawnDelay;
    private int wanderingTraderSpawnChance;
    @Nullable
    private UUID wanderingTraderId;
    private final Set<String> knownServerBrands;
    private boolean wasModded;
    private final TimerQueue<MinecraftServer> scheduledEvents;

    private PrimaryLevelData(@Nullable DataFixer dataFixer, int i, @Nullable CompoundTag compoundTag, boolean bl, int j, int k, int l, long m, long n, int o, int p, int q, boolean bl2, int r, boolean bl3, boolean bl4, boolean bl5, WorldBorder.Settings settings, int s, int t, @Nullable UUID uUID, LinkedHashSet<String> linkedHashSet, LinkedHashSet<String> linkedHashSet2, Set<String> set, TimerQueue<MinecraftServer> timerQueue, @Nullable CompoundTag compoundTag2, CompoundTag compoundTag3, LevelSettings levelSettings) {
        this.fixerUpper = dataFixer;
        this.wasModded = bl;
        this.settings = levelSettings;
        this.xSpawn = j;
        this.ySpawn = k;
        this.zSpawn = l;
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
        this.knownServerBrands = linkedHashSet;
        this.loadedPlayerTag = compoundTag;
        this.playerDataVersion = i;
        this.scheduledEvents = timerQueue;
        this.enabledDataPacks = linkedHashSet2;
        this.disabledDataPacks = set;
        this.customBossEvents = compoundTag2;
        this.endDragonFightData = compoundTag3;
    }

    public PrimaryLevelData(LevelSettings levelSettings) {
        this((DataFixer)null, SharedConstants.getCurrentVersion().getWorldVersion(), (CompoundTag)null, false, 0, 0, 0, 0L, 0L, 19133, 0, 0, false, 0, false, false, false, WorldBorder.DEFAULT_SETTINGS, 0, 0, (UUID)null, Sets.newLinkedHashSet(), Sets.newLinkedHashSet(), Sets.newHashSet(), new TimerQueue(TimerCallbacks.SERVER_CALLBACKS), (CompoundTag)null, new CompoundTag(), levelSettings.copy());
    }

    public static PrimaryLevelData parse(Dynamic<Tag> dynamic, DataFixer dataFixer, int i, @Nullable CompoundTag compoundTag, LevelSettings levelSettings, LevelVersion levelVersion) {
        long l = dynamic.get("Time").asLong(0L);
        OptionalDynamic<?> optionalDynamic = dynamic.get("DataPacks");
        CompoundTag compoundTag2 = (CompoundTag)dynamic.get("DragonFight").result().map(Dynamic::getValue).orElseGet(() -> {
            return (Tag)dynamic.get("DimensionData").get("1").get("DragonFight").orElseEmptyMap().getValue();
        });
        return new PrimaryLevelData(dataFixer, i, compoundTag, dynamic.get("WasModded").asBoolean(false), dynamic.get("SpawnX").asInt(0), dynamic.get("SpawnY").asInt(0), dynamic.get("SpawnZ").asInt(0), l, dynamic.get("DayTime").asLong(l), levelVersion.levelDataVersion(), dynamic.get("clearWeatherTime").asInt(0), dynamic.get("rainTime").asInt(0), dynamic.get("raining").asBoolean(false), dynamic.get("thunderTime").asInt(0), dynamic.get("thundering").asBoolean(false), dynamic.get("initialized").asBoolean(true), dynamic.get("DifficultyLocked").asBoolean(false), WorldBorder.Settings.read(dynamic, WorldBorder.DEFAULT_SETTINGS), dynamic.get("WanderingTraderSpawnDelay").asInt(0), dynamic.get("WanderingTraderSpawnChance").asInt(0), (UUID)dynamic.get("WanderingTraderId").read(SerializableUUID.CODEC).result().map(SerializableUUID::value).orElse((Object)null), (LinkedHashSet)dynamic.get("ServerBrands").asStream().flatMap((dynamicx) -> {
            return Util.toStream(dynamicx.asString().result());
        }).collect(Collectors.toCollection(Sets::newLinkedHashSet)), (LinkedHashSet)optionalDynamic.get("Enabled").asStream().flatMap((dynamicx) -> {
            return Util.toStream(dynamicx.asString().result());
        }).collect(Collectors.toCollection(Sets::newLinkedHashSet)), (Set)optionalDynamic.get("Disabled").asStream().flatMap((dynamicx) -> {
            return Util.toStream(dynamicx.asString().result());
        }).collect(Collectors.toSet()), new TimerQueue(TimerCallbacks.SERVER_CALLBACKS, dynamic.get("ScheduledEvents").asStream()), (CompoundTag)dynamic.get("CustomBossEvents").orElseEmptyMap().getValue(), compoundTag2, levelSettings);
    }

    public CompoundTag createTag(@Nullable CompoundTag compoundTag) {
        this.updatePlayerTag();
        if (compoundTag == null) {
            compoundTag = this.loadedPlayerTag;
        }

        CompoundTag compoundTag2 = new CompoundTag();
        this.setTagData(compoundTag2, compoundTag);
        return compoundTag2;
    }

    private void setTagData(CompoundTag compoundTag, CompoundTag compoundTag2) {
        ListTag listTag = new ListTag();
        this.knownServerBrands.stream().map(StringTag::valueOf).forEach(listTag::add);
        compoundTag.put("ServerBrands", listTag);
        compoundTag.putBoolean("WasModded", this.wasModded);
        CompoundTag compoundTag3 = new CompoundTag();
        compoundTag3.putString("Name", SharedConstants.getCurrentVersion().getName());
        compoundTag3.putInt("Id", SharedConstants.getCurrentVersion().getWorldVersion());
        compoundTag3.putBoolean("Snapshot", !SharedConstants.getCurrentVersion().isStable());
        compoundTag.put("Version", compoundTag3);
        compoundTag.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
        DataResult var10000 = WorldGenSettings.CODEC.encodeStart(NbtOps.INSTANCE, this.settings.worldGenSettings());
        Logger var10002 = LOGGER;
        var10002.getClass();
        var10000.resultOrPartial(Util.prefix("WorldGenSettings: ", var10002::error)).ifPresent((tag) -> {
            compoundTag.put("WorldGenSettings", tag);
        });
        compoundTag.putInt("GameType", this.settings.gameType().getId());
        compoundTag.putInt("SpawnX", this.xSpawn);
        compoundTag.putInt("SpawnY", this.ySpawn);
        compoundTag.putInt("SpawnZ", this.zSpawn);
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
        compoundTag.put("DragonFight", this.endDragonFightData);
        if (compoundTag2 != null) {
            compoundTag.put("Player", compoundTag2);
        }

        CompoundTag compoundTag4 = new CompoundTag();
        ListTag listTag2 = new ListTag();
        Iterator var7 = this.enabledDataPacks.iterator();

        while(var7.hasNext()) {
            String string = (String)var7.next();
            listTag2.add(StringTag.valueOf(string));
        }

        compoundTag4.put("Enabled", listTag2);
        ListTag listTag3 = new ListTag();
        Iterator var11 = this.disabledDataPacks.iterator();

        while(var11.hasNext()) {
            String string2 = (String)var11.next();
            listTag3.add(StringTag.valueOf(string2));
        }

        compoundTag4.put("Disabled", listTag3);
        compoundTag.put("DataPacks", compoundTag4);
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

    public int getXSpawn() {
        return this.xSpawn;
    }

    public int getYSpawn() {
        return this.ySpawn;
    }

    public int getZSpawn() {
        return this.zSpawn;
    }

    public long getGameTime() {
        return this.gameTime;
    }

    public long getDayTime() {
        return this.dayTime;
    }

    private void updatePlayerTag() {
        if (!this.upgradedPlayerTag && this.loadedPlayerTag != null) {
            if (this.playerDataVersion < SharedConstants.getCurrentVersion().getWorldVersion()) {
                if (this.fixerUpper == null) {
                    throw (NullPointerException)Util.pauseInIde(new NullPointerException("Fixer Upper not set inside LevelData, and the player tag is not upgraded."));
                }

                this.loadedPlayerTag = NbtUtils.update(this.fixerUpper, DataFixTypes.PLAYER, this.loadedPlayerTag, this.playerDataVersion);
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

    public void setGameTime(long l) {
        this.gameTime = l;
    }

    public void setDayTime(long l) {
        this.dayTime = l;
    }

    public void setSpawn(BlockPos blockPos) {
        this.xSpawn = blockPos.getX();
        this.ySpawn = blockPos.getY();
        this.zSpawn = blockPos.getZ();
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

    public void fillCrashReportCategory(CrashReportCategory crashReportCategory) {
        ServerLevelData.super.fillCrashReportCategory(crashReportCategory);
        WorldData.super.fillCrashReportCategory(crashReportCategory);
    }

    public WorldGenSettings worldGenSettings() {
        return this.settings.worldGenSettings();
    }

    public CompoundTag endDragonFightData() {
        return this.endDragonFightData;
    }

    public void setEndDragonFightData(CompoundTag compoundTag) {
        this.endDragonFightData = compoundTag;
    }

    public Set<String> getDisabledDataPacks() {
        return this.disabledDataPacks;
    }

    public Set<String> getEnabledDataPacks() {
        return this.enabledDataPacks;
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

    public ServerLevelData overworldData() {
        return this;
    }

    @Environment(EnvType.CLIENT)
    public LevelSettings getLevelSettings() {
        return this.settings.copy();
    }
}

