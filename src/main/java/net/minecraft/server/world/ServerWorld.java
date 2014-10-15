package net.minecraft.server.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4943;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCategory;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.LightningBoltEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobSpawnerHelper;
import net.minecraft.entity.PortalTeleporter;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.Tradable;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.BlockActionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnGlobalS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.scoreboard.ScoreboardState;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerWorldManager;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.ScheduledTick;
import net.minecraft.util.ThreadExecutor;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.class_797;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.village.VillageState;
import net.minecraft.village.ZombieSiegeManager;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.LayeredBiomeSource;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkProvider;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.ChunkStorage;
import net.minecraft.world.chunk.ServerChunkProvider;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.feature.BonusChestFeature;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerWorld extends World implements ThreadExecutor {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftServer server;
    private final EntityTracker entityTracker;
    private final PlayerWorldManager playerWorldManager;
    private final Set field_2811 = Sets.newHashSet();
    private final TreeSet scheduledTicks = new TreeSet();
    private final Map entitiesByUuid = Maps.newHashMap();
    public ServerChunkProvider chunkCache;
    public boolean savingDisabled;
    private boolean ready;
    private int idleTimeout;
    private final PortalTeleporter portalTeleporter;
    private final MobSpawnerHelper field_6728 = new MobSpawnerHelper();
    protected final ZombieSiegeManager field_11761 = new ZombieSiegeManager(this);
    private class_797[] field_2815 = new class_797[]{new class_797(null), new class_797(null)};
    private int field_2816;
    private static final List BONUS_CHEST_LOOT_TABLE = Lists.newArrayList(
        new WeightedRandomChestContent(Items.STICK, 0, 1, 3, 10),
        new WeightedRandomChestContent(Item.fromBlock(Blocks.PLANKS), 0, 1, 3, 10),
        new WeightedRandomChestContent(Item.fromBlock(Blocks.LOG), 0, 1, 3, 10),
        new WeightedRandomChestContent(Items.STONE_AXE, 0, 1, 1, 3),
        new WeightedRandomChestContent(Items.WOODEN_AXE, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.STONE_PICKAXE, 0, 1, 1, 3),
        new WeightedRandomChestContent(Items.WOODEN_PICKAXE, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.APPLE, 0, 2, 3, 5),
        new WeightedRandomChestContent(Items.BREAD, 0, 2, 3, 3),
        new WeightedRandomChestContent(Item.fromBlock(Blocks.LOG2), 0, 1, 3, 10)
    );
    private List field_6729 = Lists.newArrayList();

    public ServerWorld(MinecraftServer var1, SaveHandler var2, LevelProperties var3, int var4, Profiler var5) {
        super(var2, var3, Dimension.getById(var4), var5, false);
        this.server = var1;
        this.entityTracker = new EntityTracker(this);
        this.playerWorldManager = new PlayerWorldManager(this);
        this.dimension.copyFromWorld(this);
        this.chunkProvider = this.getChunkCache();
        this.portalTeleporter = new PortalTeleporter(this);
        this.calculateAmbientDarkness();
        this.initWeatherGradients();
        this.getWorldBorder().setMaxWorldBorderRadius(var1.getMaxWorldBorderRadius());
    }

    @Override
    public World getWorld() {
        this.persistentStateManager = new PersistentStateManager(this.saveHandler);
        String var1 = VillageState.getId(this.dimension);
        VillageState var2 = (VillageState)this.persistentStateManager.getOrCreate(VillageState.class, var1);
        if (var2 == null) {
            this.villageState = new VillageState(this);
            this.persistentStateManager.replace(var1, this.villageState);
        } else {
            this.villageState = var2;
            this.villageState.setWorld(this);
        }

        this.scoreboard = new ServerScoreboard(this.server);
        ScoreboardState var3 = (ScoreboardState)this.persistentStateManager.getOrCreate(ScoreboardState.class, "scoreboard");
        if (var3 == null) {
            var3 = new ScoreboardState();
            this.persistentStateManager.replace("scoreboard", var3);
        }

        var3.setScoreboard(this.scoreboard);
        ((ServerScoreboard)this.scoreboard).setScoreboardState(var3);
        this.getWorldBorder().setCenter(this.levelProperties.getBorderCenterX(), this.levelProperties.getBorderCenterZ());
        this.getWorldBorder().setDamagePerBlock(this.levelProperties.getBorderDamagePerBlock());
        this.getWorldBorder().setSafeZone(this.levelProperties.getSafeZone());
        this.getWorldBorder().setWarningBlocks(this.levelProperties.getBorderWarningBlocks());
        this.getWorldBorder().setWarningTime(this.levelProperties.getBorderWarningTime());
        if (this.levelProperties.getBorderSizeLerpTime() > 0L) {
            this.getWorldBorder()
                .interpolateSize(
                    this.levelProperties.getBorderSize(), this.levelProperties.getBorderSizeLerpTarget(), this.levelProperties.getBorderSizeLerpTime()
                );
        } else {
            this.getWorldBorder().setSize(this.levelProperties.getBorderSize());
        }

        return this;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getLevelProperties().isHardcore() && this.getGlobalDifficulty() != Difficulty.HARD) {
            this.getLevelProperties().setDifficulty(Difficulty.HARD);
        }

        this.dimension.getBiomeSource().method_3859();
        if (this.isReady()) {
            if (this.getGameRules().getBoolean("doDaylightCycle")) {
                long var1 = this.levelProperties.getTimeOfDay() + 24000L;
                this.levelProperties.setDayTime(var1 - var1 % 24000L);
            }

            this.awakenPlayers();
        }

        this.profiler.push("mobSpawner");
        if (this.getGameRules().getBoolean("doMobSpawning") && this.levelProperties.getGeneratorType() != LevelGeneratorType.DEBUG) {
            this.field_6728.tickSpawners(this, this.spawnAnimals, this.spawnMonsters, this.levelProperties.getTime() % 400L == 0L);
        }

        this.profiler.swap("chunkSource");
        this.chunkProvider.tickChunks();
        int var3 = this.method_3597(1.0F);
        if (var3 != this.getAmbientDarkness()) {
            this.setAmbientDarkness(var3);
        }

        this.levelProperties.setTime(this.levelProperties.getTime() + 1L);
        if (this.getGameRules().getBoolean("doDaylightCycle")) {
            this.levelProperties.setDayTime(this.levelProperties.getTimeOfDay() + 1L);
        }

        this.profiler.swap("tickPending");
        this.method_3644(false);
        this.profiler.swap("tickBlocks");
        this.tickBlocks();
        this.profiler.swap("chunkMap");
        this.playerWorldManager.method_2111();
        this.profiler.swap("village");
        this.villageState.method_2839();
        this.field_11761.method_2835();
        this.profiler.swap("portalForcer");
        this.portalTeleporter.method_4698(this.getLastUpdateTime());
        this.profiler.pop();
        this.method_2131();
    }

    public SpawnEntry method_10754(EntityCategory var1, BlockPos var2) {
        List var3 = this.getChunkProvider().getSpawnEntries(var1, var2);
        return var3 != null && !var3.isEmpty() ? (SpawnEntry)Weighting.method_10887(this.random, var3) : null;
    }

    public boolean method_10753(EntityCategory var1, SpawnEntry var2, BlockPos var3) {
        List var4 = this.getChunkProvider().getSpawnEntries(var1, var3);
        return var4 != null && !var4.isEmpty() ? var4.contains(var2) : false;
    }

    @Override
    public void updateSleepingStatus() {
        this.ready = false;
        if (!this.playerEntities.isEmpty()) {
            int var1 = 0;
            int var2 = 0;

            for (PlayerEntity var4 : this.playerEntities) {
                if (var4.isSpectator()) {
                    var1++;
                } else if (var4.isSleeping()) {
                    var2++;
                }
            }

            this.ready = var2 > 0 && var2 >= this.playerEntities.size() - var1;
        }
    }

    protected void awakenPlayers() {
        this.ready = false;

        for (PlayerEntity var2 : this.playerEntities) {
            if (var2.isSleeping()) {
                var2.awaken(false, false, true);
            }
        }

        this.resetWeather();
    }

    private void resetWeather() {
        this.levelProperties.setRainTime(0);
        this.levelProperties.setRaining(false);
        this.levelProperties.setThunderTime(0);
        this.levelProperties.setThundering(false);
    }

    public boolean isReady() {
        if (this.ready && !this.isClient) {
            for (PlayerEntity var2 : this.playerEntities) {
                if (var2.isSpectator() || !var2.isSleepingLongEnough()) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setDefaultSpawnClient() {
        if (this.levelProperties.getSpawnY() <= 0) {
            this.levelProperties.setSpawnY(64);
        }

        int var1 = this.levelProperties.getSpawnX();
        int var2 = this.levelProperties.getSpawnZ();
        int var3 = 0;

        while (this.getBlockAt(new BlockPos(var1, 0, var2)).getMaterial() == Material.AIR) {
            var1 += this.random.nextInt(8) - this.random.nextInt(8);
            var2 += this.random.nextInt(8) - this.random.nextInt(8);
            if (++var3 == 10000) {
                break;
            }
        }

        this.levelProperties.setSpawnX(var1);
        this.levelProperties.setSpawnZ(var2);
    }

    @Override
    protected void tickBlocks() {
        super.tickBlocks();
        if (this.levelProperties.getGeneratorType() == LevelGeneratorType.DEBUG) {
            for (ChunkPos var22 : this.field_4530) {
                this.getChunk(var22.x, var22.z).populateBlockEntities(false);
            }
        } else {
            int var1 = 0;
            int var2 = 0;

            for (ChunkPos var4 : this.field_4530) {
                int var5 = var4.x * 16;
                int var6 = var4.z * 16;
                this.profiler.push("getChunk");
                Chunk var7 = this.getChunk(var4.x, var4.z);
                this.method_3605(var5, var6, var7);
                this.profiler.swap("tickChunk");
                var7.populateBlockEntities(false);
                this.profiler.swap("thunder");
                if (this.random.nextInt(100000) == 0 && this.isRaining() && this.isThundering()) {
                    this.lcgBlockSeed = this.lcgBlockSeed * 3 + 1013904223;
                    int var8 = this.lcgBlockSeed >> 2;
                    BlockPos var9 = this.method_10749(new BlockPos(var5 + (var8 & 15), 0, var6 + (var8 >> 8 & 15)));
                    if (this.hasRain(var9)) {
                        this.addEntity(new LightningBoltEntity(this, var9.getX(), var9.getY(), var9.getZ()));
                    }
                }

                this.profiler.swap("iceandsnow");
                if (this.random.nextInt(16) == 0) {
                    this.lcgBlockSeed = this.lcgBlockSeed * 3 + 1013904223;
                    int var23 = this.lcgBlockSeed >> 2;
                    BlockPos var25 = this.method_8562(new BlockPos(var5 + (var23 & 15), 0, var6 + (var23 >> 8 & 15)));
                    BlockPos var10 = var25.down();
                    if (this.canWaterNotFreezeAt(var10)) {
                        this.setBlockState(var10, Blocks.ICE.getDefaultState());
                    }

                    if (this.isRaining() && this.method_8552(var25, true)) {
                        this.setBlockState(var25, Blocks.SNOW_LAYER.getDefaultState());
                    }

                    if (this.isRaining() && this.getBiome(var10).method_3830()) {
                        this.getBlockState(var10).getBlock().onRainTick(this, var10);
                    }
                }

                this.profiler.swap("tickBlocks");
                int var24 = this.getGameRules().getInt("randomTickSpeed");
                if (var24 > 0) {
                    for (ChunkSection var12 : var7.getBlockStorage()) {
                        if (var12 != null && var12.hasTickableBlocks()) {
                            for (int var13 = 0; var13 < var24; var13++) {
                                this.lcgBlockSeed = this.lcgBlockSeed * 3 + 1013904223;
                                int var14 = this.lcgBlockSeed >> 2;
                                int var15 = var14 & 15;
                                int var16 = var14 >> 8 & 15;
                                int var17 = var14 >> 16 & 15;
                                var2++;
                                BlockPos var18 = new BlockPos(var15 + var5, var17 + var12.getYOffset(), var16 + var6);
                                BlockState var19 = var12.getBlockState(var15, var17, var16);
                                Block var20 = var19.getBlock();
                                if (var20.ticksRandomly()) {
                                    var1++;
                                    var20.onRandomTick(this, var18, var19, this.random);
                                }
                            }
                        }
                    }
                }

                this.profiler.pop();
            }
        }
    }

    protected BlockPos method_10749(BlockPos var1) {
        BlockPos var2 = this.method_8562(var1);
        Box var3 = new Box(var2, new BlockPos(var2.getX(), this.getMaxBuildHeight(), var2.getZ())).expand(3.0, 3.0, 3.0);
        List var4 = this.getEntitiesInBox(LivingEntity.class, var3, new class_4943(this));
        return !var4.isEmpty() ? ((LivingEntity)var4.get(this.random.nextInt(var4.size()))).getBlockPos() : var2;
    }

    @Override
    public boolean hasScheduledTick(BlockPos var1, Block var2) {
        ScheduledTick var3 = new ScheduledTick(var1, var2);
        return this.field_6729.contains(var3);
    }

    @Override
    public void createAndScheduleBlockTick(BlockPos var1, Block var2, int var3) {
        this.createAndScheduleBlockTick(var1, var2, var3, 0);
    }

    @Override
    public void createAndScheduleBlockTick(BlockPos var1, Block var2, int var3, int var4) {
        ScheduledTick var5 = new ScheduledTick(var1, var2);
        byte var6 = 0;
        if (this.immediateUpdates && var2.getMaterial() != Material.AIR) {
            if (var2.doImmediateUpdates()) {
                var6 = 8;
                if (this.isRegionLoaded(var5.pos.add(-var6, -var6, -var6), var5.pos.add(var6, var6, var6))) {
                    BlockState var7 = this.getBlockState(var5.pos);
                    if (var7.getBlock().getMaterial() != Material.AIR && var7.getBlock() == var5.getBlock()) {
                        var7.getBlock().onScheduledTick(this, var5.pos, var7, this.random);
                    }
                }

                return;
            }

            var3 = 1;
        }

        if (this.isRegionLoaded(var1.add(-var6, -var6, -var6), var1.add(var6, var6, var6))) {
            if (var2.getMaterial() != Material.AIR) {
                var5.setTime(var3 + this.levelProperties.getTime());
                var5.setPriority(var4);
            }

            if (!this.field_2811.contains(var5)) {
                this.field_2811.add(var5);
                this.scheduledTicks.add(var5);
            }
        }
    }

    @Override
    public void scheduleTick(BlockPos var1, Block var2, int var3, int var4) {
        ScheduledTick var5 = new ScheduledTick(var1, var2);
        var5.setPriority(var4);
        if (var2.getMaterial() != Material.AIR) {
            var5.setTime(var3 + this.levelProperties.getTime());
        }

        if (!this.field_2811.contains(var5)) {
            this.field_2811.add(var5);
            this.scheduledTicks.add(var5);
        }
    }

    @Override
    public void tickEntities() {
        if (this.playerEntities.isEmpty()) {
            if (this.idleTimeout++ >= 1200) {
                return;
            }
        } else {
            this.resetIdleTimeout();
        }

        super.tickEntities();
    }

    public void resetIdleTimeout() {
        this.idleTimeout = 0;
    }

    @Override
    public boolean method_3644(boolean var1) {
        if (this.levelProperties.getGeneratorType() == LevelGeneratorType.DEBUG) {
            return false;
        }

        int var2 = this.scheduledTicks.size();
        if (var2 != this.field_2811.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        }

        if (var2 > 1000) {
            var2 = 1000;
        }

        this.profiler.push("cleaning");

        for (int var3 = 0; var3 < var2; var3++) {
            ScheduledTick var4 = (ScheduledTick)this.scheduledTicks.first();
            if (!var1 && var4.time > this.levelProperties.getTime()) {
                break;
            }

            this.scheduledTicks.remove(var4);
            this.field_2811.remove(var4);
            this.field_6729.add(var4);
        }

        this.profiler.pop();
        this.profiler.push("ticking");
        Iterator var11 = this.field_6729.iterator();

        while (var11.hasNext()) {
            ScheduledTick var12 = (ScheduledTick)var11.next();
            var11.remove();
            byte var5 = 0;
            if (this.isRegionLoaded(var12.pos.add(-var5, -var5, -var5), var12.pos.add(var5, var5, var5))) {
                BlockState var6 = this.getBlockState(var12.pos);
                if (var6.getBlock().getMaterial() != Material.AIR && Block.areBlocksEqual(var6.getBlock(), var12.getBlock())) {
                    try {
                        var6.getBlock().onScheduledTick(this, var12.pos, var6, this.random);
                    } catch (Throwable var10) {
                        CrashReport var8 = CrashReport.create(var10, "Exception while ticking a block");
                        CrashReportSection var9 = var8.addElement("Block being ticked");
                        CrashReportSection.addBlockInfo(var9, var12.pos, var6);
                        throw new CrashException(var8);
                    }
                }
            } else {
                this.createAndScheduleBlockTick(var12.pos, var12.getBlock(), 0);
            }
        }

        this.profiler.pop();
        this.field_6729.clear();
        return !this.scheduledTicks.isEmpty();
    }

    @Override
    public List getScheduledTicks(Chunk var1, boolean var2) {
        ChunkPos var3 = var1.getChunkPos();
        int var4 = (var3.x << 4) - 2;
        int var5 = var4 + 16 + 2;
        int var6 = (var3.z << 4) - 2;
        int var7 = var6 + 16 + 2;
        return this.getScheduledTicks(new BlockBox(var4, 0, var6, var5, 256, var7), var2);
    }

    @Override
    public List getScheduledTicks(BlockBox var1, boolean var2) {
        ArrayList var3 = null;

        for (int var4 = 0; var4 < 2; var4++) {
            Iterator var5;
            if (var4 == 0) {
                var5 = this.scheduledTicks.iterator();
            } else {
                var5 = this.field_6729.iterator();
                if (!this.field_6729.isEmpty()) {
                    LOGGER.debug("toBeTicked = " + this.field_6729.size());
                }
            }

            while (var5.hasNext()) {
                ScheduledTick var6 = (ScheduledTick)var5.next();
                BlockPos var7 = var6.pos;
                if (var7.getX() >= var1.minX && var7.getX() < var1.maxX && var7.getZ() >= var1.minZ && var7.getZ() < var1.maxZ) {
                    if (var2) {
                        this.field_2811.remove(var6);
                        var5.remove();
                    }

                    if (var3 == null) {
                        var3 = Lists.newArrayList();
                    }

                    var3.add(var6);
                }
            }
        }

        return var3;
    }

    @Override
    public void checkChunk(Entity var1, boolean var2) {
        if (!this.method_10756() && (var1 instanceof AnimalEntity || var1 instanceof WaterCreatureEntity)) {
            var1.remove();
        }

        if (!this.method_10755() && var1 instanceof Tradable) {
            var1.remove();
        }

        super.checkChunk(var1, var2);
    }

    private boolean method_10755() {
        return this.server.shouldSpawnNpcs();
    }

    private boolean method_10756() {
        return this.server.shouldSpawnAnimals();
    }

    @Override
    protected ChunkProvider getChunkCache() {
        ChunkStorage var1 = this.saveHandler.getChunkWriter(this.dimension);
        this.chunkCache = new ServerChunkProvider(this, var1, this.dimension.createChunkGenerator());
        return this.chunkCache;
    }

    public List method_2134(int var1, int var2, int var3, int var4, int var5, int var6) {
        ArrayList var7 = Lists.newArrayList();

        for (int var8 = 0; var8 < this.blockEntities.size(); var8++) {
            BlockEntity var9 = (BlockEntity)this.blockEntities.get(var8);
            BlockPos var10 = var9.getPos();
            if (var10.getX() >= var1 && var10.getY() >= var2 && var10.getZ() >= var3 && var10.getX() < var4 && var10.getY() < var5 && var10.getZ() < var6) {
                var7.add(var9);
            }
        }

        return var7;
    }

    @Override
    public boolean canPlayerModifyAt(PlayerEntity var1, BlockPos var2) {
        return !this.server.isSpawnProtected(this, var2, var1) && this.getWorldBorder().contains(var2);
    }

    @Override
    public void setPropertiesInitialized(LevelInfo var1) {
        if (!this.levelProperties.isInitialized()) {
            try {
                this.init(var1);
                if (this.levelProperties.getGeneratorType() == LevelGeneratorType.DEBUG) {
                    this.setDebugLevelProperties();
                }

                super.setPropertiesInitialized(var1);
            } catch (Throwable var6) {
                CrashReport var3 = CrashReport.create(var6, "Exception initializing level");

                try {
                    this.addToCrashReport(var3);
                } catch (Throwable var5) {
                }

                throw new CrashException(var3);
            }

            this.levelProperties.setInitialized(true);
        }
    }

    private void setDebugLevelProperties() {
        this.levelProperties.setStructures(false);
        this.levelProperties.setCheats(true);
        this.levelProperties.setRaining(false);
        this.levelProperties.setThundering(false);
        this.levelProperties.setClearWeatherTime(1000000000);
        this.levelProperties.setDayTime(6000L);
        this.levelProperties.getGameMode(GameMode.SPECTATOR);
        this.levelProperties.setHardcore(false);
        this.levelProperties.setDifficulty(Difficulty.PEACEFUL);
        this.levelProperties.setDifficultyLocked(true);
        this.getGameRules().setGameRule("doDaylightCycle", "false");
    }

    private void init(LevelInfo var1) {
        if (!this.dimension.containsWorldSpawn()) {
            this.levelProperties.setSpawnPos(BlockPos.ORIGIN.up(this.dimension.getAverageYLevel()));
        } else if (this.levelProperties.getGeneratorType() == LevelGeneratorType.DEBUG) {
            this.levelProperties.setSpawnPos(BlockPos.ORIGIN.up());
        } else {
            this.field_4523 = true;
            LayeredBiomeSource var2 = this.dimension.getBiomeSource();
            List var3 = var2.getBiomes();
            Random var4 = new Random(this.getSeed());
            BlockPos var5 = var2.method_3855(0, 0, 256, var3, var4);
            int var6 = 0;
            int var7 = this.dimension.getAverageYLevel();
            int var8 = 0;
            if (var5 != null) {
                var6 = var5.getX();
                var8 = var5.getZ();
            } else {
                LOGGER.warn("Unable to find spawn biome");
            }

            int var9 = 0;

            while (!this.dimension.isSpawnableBlock(var6, var8)) {
                var6 += var4.nextInt(64) - var4.nextInt(64);
                var8 += var4.nextInt(64) - var4.nextInt(64);
                if (++var9 == 1000) {
                    break;
                }
            }

            this.levelProperties.setSpawnPos(new BlockPos(var6, var7, var8));
            this.field_4523 = false;
            if (var1.hasBonusChest()) {
                this.placeBonusChest();
            }
        }
    }

    protected void placeBonusChest() {
        BonusChestFeature var1 = new BonusChestFeature(BONUS_CHEST_LOOT_TABLE, 10);

        for (int var2 = 0; var2 < 10; var2++) {
            int var3 = this.levelProperties.getSpawnX() + this.random.nextInt(6) - this.random.nextInt(6);
            int var4 = this.levelProperties.getSpawnZ() + this.random.nextInt(6) - this.random.nextInt(6);
            BlockPos var5 = this.getTopPosition(new BlockPos(var3, 0, var4)).up();
            if (var1.generate(this, this.random, var5)) {
                break;
            }
        }
    }

    public BlockPos getForcedSpawnPoint() {
        return this.dimension.getForcedSpawnPoint();
    }

    public void save(boolean var1, ProgressListener var2) {
        if (this.chunkProvider.isSavingEnabled()) {
            if (var2 != null) {
                var2.setTitle("Saving level");
            }

            this.method_2132();
            if (var2 != null) {
                var2.setTask("Saving chunks");
            }

            this.chunkProvider.saveChunks(var1, var2);

            for (Chunk var5 : Lists.newArrayList(this.chunkCache.getChunks())) {
                if (var5 != null && !this.playerWorldManager.method_8116(var5.chunkX, var5.chunkZ)) {
                    this.chunkCache.scheduleUnload(var5.chunkX, var5.chunkZ);
                }
            }
        }
    }

    public void method_5323() {
        if (this.chunkProvider.isSavingEnabled()) {
            this.chunkProvider.flushChunks();
        }
    }

    protected void method_2132() {
        this.readSaveLock();
        this.levelProperties.setBorderSize(this.getWorldBorder().getOldSize());
        this.levelProperties.setBorderCenterX(this.getWorldBorder().getCenterX());
        this.levelProperties.setBorderCenterZ(this.getWorldBorder().getCenterZ());
        this.levelProperties.setSafeZone(this.getWorldBorder().getSafeZone());
        this.levelProperties.setBorderDamagePerBlock(this.getWorldBorder().getBorderDamagePerBlock());
        this.levelProperties.setBorderWarningBlocks(this.getWorldBorder().getWarningBlocks());
        this.levelProperties.setBorderWarningTime(this.getWorldBorder().getWarningTime());
        this.levelProperties.setBorderSizeLerpTarget(this.getWorldBorder().getTargetSize());
        this.levelProperties.setBorderSizeLerpTime(this.getWorldBorder().getInterpolationDuration());
        this.saveHandler.saveWorld(this.levelProperties, this.server.getPlayerManager().getUserData());
        this.persistentStateManager.save();
    }

    @Override
    protected void onEntitySpawned(Entity var1) {
        super.onEntitySpawned(var1);
        this.idToEntity.set(var1.getEntityId(), var1);
        this.entitiesByUuid.put(var1.getUuid(), var1);
        Entity[] var2 = var1.getParts();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.length; var3++) {
                this.idToEntity.set(var2[var3].getEntityId(), var2[var3]);
            }
        }
    }

    @Override
    protected void onEntityRemoved(Entity var1) {
        super.onEntityRemoved(var1);
        this.idToEntity.remove(var1.getEntityId());
        this.entitiesByUuid.remove(var1.getUuid());
        Entity[] var2 = var1.getParts();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.length; var3++) {
                this.idToEntity.remove(var2[var3].getEntityId());
            }
        }
    }

    @Override
    public boolean addEntity(Entity var1) {
        if (super.addEntity(var1)) {
            this.server.getPlayerManager().sendToAround(var1.x, var1.y, var1.z, 512.0, this.dimension.getType(), new EntitySpawnGlobalS2CPacket(var1));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void sendEntityStatus(Entity var1, byte var2) {
        this.getEntityTracker().sendToAllTrackingEntities(var1, new EntityStatusS2CPacket(var1, var2));
    }

    @Override
    public Explosion createExplosion(Entity var1, double var2, double var4, double var6, float var8, boolean var9, boolean var10) {
        Explosion var11 = new Explosion(this, var1, var2, var4, var6, var8, var9, var10);
        var11.collectBlocksAndDamageEntities();
        var11.affectWorld(false);
        if (!var10) {
            var11.clearAffectedBlocks();
        }

        for (PlayerEntity var13 : this.playerEntities) {
            if (var13.squaredDistanceTo(var2, var4, var6) < 4096.0) {
                ((ServerPlayerEntity)var13)
                    .networkHandler
                    .sendPacket(new ExplosionS2CPacket(var2, var4, var6, var8, var11.getAffectedBlocks(), (Vec3d)var11.getAffectedPlayers().get(var13)));
            }
        }

        return var11;
    }

    @Override
    public void addBlockAction(BlockPos var1, Block var2, int var3, int var4) {
        BlockAction var5 = new BlockAction(var1, var2, var3, var4);

        for (BlockAction var7 : this.field_2815[this.field_2816]) {
            if (var7.equals(var5)) {
                return;
            }
        }

        this.field_2815[this.field_2816].add(var5);
    }

    private void method_2131() {
        while (!this.field_2815[this.field_2816].isEmpty()) {
            int var1 = this.field_2816;
            this.field_2816 ^= 1;

            for (BlockAction var3 : this.field_2815[var1]) {
                if (this.method_2137(var3)) {
                    this.server
                        .getPlayerManager()
                        .sendToAround(
                            var3.getPos().getX(),
                            var3.getPos().getY(),
                            var3.getPos().getZ(),
                            64.0,
                            this.dimension.getType(),
                            new BlockActionS2CPacket(var3.getPos(), var3.getBlock(), var3.getType(), var3.getData())
                        );
                }
            }

            this.field_2815[var1].clear();
        }
    }

    private boolean method_2137(BlockAction var1) {
        BlockState var2 = this.getBlockState(var1.getPos());
        return var2.getBlock() == var1.getBlock() ? var2.getBlock().onEvent(this, var1.getPos(), var2, var1.getType(), var1.getData()) : false;
    }

    public void close() {
        this.saveHandler.clear();
    }

    @Override
    protected void tickWeather() {
        boolean var1 = this.isRaining();
        super.tickWeather();
        if (this.rainGradientPrev != this.rainGradient) {
            this.server.getPlayerManager().sendToDimension(new GameStateChangeS2CPacket(7, this.rainGradient), this.dimension.getType());
        }

        if (this.thunderGradientPrev != this.thunderGradient) {
            this.server.getPlayerManager().sendToDimension(new GameStateChangeS2CPacket(8, this.thunderGradient), this.dimension.getType());
        }

        if (var1 != this.isRaining()) {
            if (var1) {
                this.server.getPlayerManager().sendToAll(new GameStateChangeS2CPacket(2, 0.0F));
            } else {
                this.server.getPlayerManager().sendToAll(new GameStateChangeS2CPacket(1, 0.0F));
            }

            this.server.getPlayerManager().sendToAll(new GameStateChangeS2CPacket(7, this.rainGradient));
            this.server.getPlayerManager().sendToAll(new GameStateChangeS2CPacket(8, this.thunderGradient));
        }
    }

    @Override
    protected int getNextMapId() {
        return this.server.getPlayerManager().getViewDistance();
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public EntityTracker getEntityTracker() {
        return this.entityTracker;
    }

    public PlayerWorldManager getPlayerWorldManager() {
        return this.playerWorldManager;
    }

    public PortalTeleporter getPortalTeleporter() {
        return this.portalTeleporter;
    }

    public void addParticle(
        ParticleType var1, double var2, double var4, double var6, int var8, double var9, double var11, double var13, double var15, int... var17
    ) {
        this.addParticle(var1, false, var2, var4, var6, var8, var9, var11, var13, var15, var17);
    }

    public void addParticle(
        ParticleType var1, boolean var2, double var3, double var5, double var7, int var9, double var10, double var12, double var14, double var16, int... var18
    ) {
        ParticleS2CPacket var19 = new ParticleS2CPacket(
            var1, var2, (float)var3, (float)var5, (float)var7, (float)var10, (float)var12, (float)var14, (float)var16, var9, var18
        );

        for (int var20 = 0; var20 < this.playerEntities.size(); var20++) {
            ServerPlayerEntity var21 = (ServerPlayerEntity)this.playerEntities.get(var20);
            BlockPos var22 = var21.getBlockPos();
            double var23 = var22.squaredDistanceTo(var3, var5, var7);
            if (var23 <= 256.0 || var2 && var23 <= 65536.0) {
                var21.networkHandler.sendPacket(var19);
            }
        }
    }

    public Entity getEntity(UUID var1) {
        return (Entity)this.entitiesByUuid.get(var1);
    }

    @Override
    public ListenableFuture submit(Runnable var1) {
        return this.server.submit(var1);
    }

    @Override
    public boolean isOnThread() {
        return this.server.isOnThread();
    }
}

