package net.minecraft.server.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.passive.Npc;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.SkeletonHorseEntity;
import net.minecraft.entity.living.mob.water.WaterMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddGlobalEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.scoreboard.SavedScoreboardData;
import net.minecraft.server.ChunkMap;
import net.minecraft.server.EntityMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.scoreboard.ServerScoreboard;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.server.world.tick.ScheduledTick;
import net.minecraft.server.world.tick.ServerTickList;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.TagManager;
import net.minecraft.text.LiteralText;
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.BonusChestFeature;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.saveddata.SavedDataDirtyMarker;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import net.minecraft.world.village.SavedVillageData;
import net.minecraft.world.village.VillageSiege;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerWorld extends World implements BlockableEventLoop {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftServer server;
    private final EntityMap entityMap;
    private final ChunkMap chunkMap;
    private final Map<UUID, Entity> entitiesByUuid = Maps.newHashMap();
    public boolean savingDisabled;
    private boolean allPlayersSleeping;
    private int idleTimeout;
    private final PortalForcer portalForcer;
    private final NaturalSpawner naturalSpawner = new NaturalSpawner();
    private final ServerTickList<Block> blockTicks = new ServerTickList<>(
        this, block -> block == null || block.defaultState().isAir(), Block.REGISTRY::getKey, Block.REGISTRY::get, this::tickBlock
    );
    private final ServerTickList<Fluid> fluidTicks = new ServerTickList<>(
        this, fluid -> fluid == null || fluid == Fluids.EMPTY, Fluid.REGISTRY::getKey, Fluid.REGISTRY::get, this::tickFluid
    );
    protected final VillageSiege villageSiege = new VillageSiege(this);
    private final ServerWorld.BlockEventQueue[] blockEvents = new ServerWorld.BlockEventQueue[]{
        new ServerWorld.BlockEventQueue(), new ServerWorld.BlockEventQueue()
    };
    private int nextBlockEventQueueIndex;

    public ServerWorld(MinecraftServer minecraftServer, WorldStorage worldStorage, WorldData worldData, int i, Profiler profiler) {
        super(worldStorage, worldData, DimensionType.byId(i).create(), profiler, false);
        this.server = minecraftServer;
        this.entityMap = new EntityMap(this);
        this.chunkMap = new ChunkMap(this);
        this.dimension.init(this);
        this.chunkSource = this.createChunkCache();
        this.portalForcer = new PortalForcer(this);
        this.initAmbientDarkness();
        this.initWeather();
        this.getWorldBorder().setMaxSize(minecraftServer.getMaxWorldSize());
    }

    @Override
    public WorldAccess load() {
        this.savedDataStorage = new SavedDataStorage(this.storage);
        String string = SavedVillageData.getId(this.dimension);
        SavedVillageData savedVillageData = this.savedDataStorage.load(SavedVillageData::new, string);
        if (savedVillageData == null) {
            this.villages = new SavedVillageData(this);
            this.savedDataStorage.set(string, this.villages);
        } else {
            this.villages = savedVillageData;
            this.villages.setWorld(this);
        }

        SavedScoreboardData savedScoreboardData = this.savedDataStorage.load(SavedScoreboardData::new, "scoreboard");
        if (savedScoreboardData == null) {
            savedScoreboardData = new SavedScoreboardData();
            this.savedDataStorage.set("scoreboard", savedScoreboardData);
        }

        savedScoreboardData.setScoreboard(this.server.getScoreboard());
        this.server.getScoreboard().addDirtyListener(new SavedDataDirtyMarker(savedScoreboardData));
        this.getWorldBorder().setCenter(this.data.getBorderCenterX(), this.data.getBorderCenterZ());
        this.getWorldBorder().setDamagePerBlock(this.data.getBorderDamagePerBlock());
        this.getWorldBorder().setSafeZone(this.data.getBorderSafeZone());
        this.getWorldBorder().setWarningDistance(this.data.getBorderWarningBlocks());
        this.getWorldBorder().setWarningTime(this.data.getBorderWarningTime());
        if (this.data.getBorderSizeLerpTime() > 0L) {
            this.getWorldBorder().setSize(this.data.getBorderSize(), this.data.getBorderSizeLerpTarget(), this.data.getBorderSizeLerpTime());
        } else {
            this.getWorldBorder().setSize(this.data.getBorderSize());
        }

        return this;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getData().isHardcore() && this.getDifficulty() != Difficulty.HARD) {
            this.getData().setDifficulty(Difficulty.HARD);
        }

        this.chunkSource.getGenerator().getBiomeSource().tick();
        if (this.canSkipNight()) {
            if (this.getGameRules().getBoolean("doDaylightCycle")) {
                long l = this.data.getTimeOfDay() + 24000L;
                this.data.setTimeOfDay(l - l % 24000L);
            }

            this.wakeSleepingPlayers();
        }

        this.profiler.push("mobSpawner");
        if (this.getGameRules().getBoolean("doMobSpawning") && this.data.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.naturalSpawner.tick(this, this.spawnAnimals, this.spawnMonsters, this.data.getTime() % 400L == 0L);
            this.getChunkSource().tickSpawners(this, this.spawnAnimals, this.spawnMonsters);
        }

        this.profiler.swap("chunkSource");
        this.chunkSource.tick();
        int i = this.calculateAmbientDarkness(1.0F);
        if (i != this.getAmbientDarkness()) {
            this.setAmbientDarkness(i);
        }

        this.data.setTime(this.data.getTime() + 1L);
        if (this.getGameRules().getBoolean("doDaylightCycle")) {
            this.data.setTimeOfDay(this.data.getTimeOfDay() + 1L);
        }

        this.profiler.swap("tickPending");
        this.doScheduledTicks();
        this.profiler.swap("tickBlocks");
        this.tickChunks();
        this.profiler.swap("chunkMap");
        this.chunkMap.tick();
        this.profiler.swap("village");
        this.villages.tick();
        this.villageSiege.tick();
        this.profiler.swap("portalForcer");
        this.portalForcer.tick(this.getTime());
        this.profiler.pop();
        this.doBlockEvents();
    }

    @Nullable
    public Biome.SpawnEntry pickSpawnEntry(MobCategory mobCategory, BlockPos blockPos) {
        List<Biome.SpawnEntry> list = this.getChunkSource().getSpawnEntries(mobCategory, blockPos);
        return list.isEmpty() ? null : WeightedPicker.pick(this.random, list);
    }

    public boolean isValidSpawnEntry(MobCategory mobCategory, Biome.SpawnEntry spawnEntry, BlockPos blockPos) {
        List<Biome.SpawnEntry> list = this.getChunkSource().getSpawnEntries(mobCategory, blockPos);
        return list != null && !list.isEmpty() ? list.contains(spawnEntry) : false;
    }

    @Override
    public void updatePlayersSleepingStatus() {
        this.allPlayersSleeping = false;
        if (!this.players.isEmpty()) {
            int i = 0;
            int j = 0;

            for (PlayerEntity playerEntity : this.players) {
                if (playerEntity.isSpectator()) {
                    i++;
                } else if (playerEntity.isSleeping()) {
                    j++;
                }
            }

            this.allPlayersSleeping = j > 0 && j >= this.players.size() - i;
        }
    }

    public ServerScoreboard getScoreboard() {
        return this.server.getScoreboard();
    }

    protected void wakeSleepingPlayers() {
        this.allPlayersSleeping = false;

        for (PlayerEntity playerEntity : this.players.stream().filter(PlayerEntity::isSleeping).collect(Collectors.toList())) {
            playerEntity.wakeUp(false, false, true);
        }

        if (this.getGameRules().getBoolean("doWeatherCycle")) {
            this.clearWeather();
        }
    }

    private void clearWeather() {
        this.data.setRainTime(0);
        this.data.setRaining(false);
        this.data.setThunderTime(0);
        this.data.setThundering(false);
    }

    public boolean canSkipNight() {
        if (this.allPlayersSleeping && !this.isClient) {
            for (PlayerEntity playerEntity : this.players) {
                if (!playerEntity.isSpectator() && !playerEntity.isSleepingLongEnough()) {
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
    public void resetSpawnPoint() {
        if (this.data.getSpawnY() <= 0) {
            this.data.setSpawnY(this.getSeaLevel() + 1);
        }

        int i = this.data.getSpawnX();
        int j = this.data.getSpawnZ();
        int k = 0;

        while (this.getTopBlockState(new BlockPos(i, 0, j)).isAir()) {
            i += this.random.nextInt(8) - this.random.nextInt(8);
            j += this.random.nextInt(8) - this.random.nextInt(8);
            if (++k == 10000) {
                break;
            }
        }

        this.data.setSpawnX(i);
        this.data.setSpawnZ(j);
    }

    @Override
    public boolean isChunkLoaded(int i, int j, boolean bl) {
        return this.isChunkLoaded(i, j);
    }

    public boolean isChunkLoaded(int i, int j) {
        return this.getChunkSource().isChunkLoaded(i, j);
    }

    protected void playerCheckLight() {
        this.profiler.push("playerCheckLight");
        if (!this.players.isEmpty()) {
            int i = this.random.nextInt(this.players.size());
            PlayerEntity playerEntity = this.players.get(i);
            int j = MathHelper.floor(playerEntity.x) + this.random.nextInt(11) - 5;
            int k = MathHelper.floor(playerEntity.y) + this.random.nextInt(11) - 5;
            int l = MathHelper.floor(playerEntity.z) + this.random.nextInt(11) - 5;
            this.checkLight(new BlockPos(j, k, l));
        }

        this.profiler.pop();
    }

    @Override
    protected void tickChunks() {
        this.playerCheckLight();
        if (this.data.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            Iterator<WorldChunk> iterator = this.chunkMap.getTickingChunks();

            while (iterator.hasNext()) {
                iterator.next().tick(false);
            }
        } else {
            int i = this.getGameRules().getInt("randomTickSpeed");
            boolean bl = this.isRaining();
            boolean bl2 = this.isThundering();
            this.profiler.push("pollingChunks");

            for (Iterator<WorldChunk> iterator2 = this.chunkMap.getTickingChunks(); iterator2.hasNext(); this.profiler.pop()) {
                this.profiler.push("getChunk");
                WorldChunk worldChunk = iterator2.next();
                int j = worldChunk.chunkX * 16;
                int k = worldChunk.chunkZ * 16;
                this.profiler.swap("checkNextLight");
                worldChunk.checkBorderLight();
                this.profiler.swap("tickChunk");
                worldChunk.tick(false);
                this.profiler.swap("thunder");
                if (bl && bl2 && this.random.nextInt(100000) == 0) {
                    this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
                    int l = this.randomTickLCG >> 2;
                    BlockPos blockPos = this.findLightningTarget(new BlockPos(j + (l & 15), 0, k + (l >> 8 & 15)));
                    if (this.isRaining(blockPos)) {
                        LocalDifficulty localDifficulty = this.getLocalDifficulty(blockPos);
                        if (this.getGameRules().getBoolean("doMobSpawning") && this.random.nextDouble() < localDifficulty.get() * 0.01) {
                            SkeletonHorseEntity skeletonHorseEntity = new SkeletonHorseEntity(this);
                            skeletonHorseEntity.setIsTrap(true);
                            skeletonHorseEntity.setBreedingAge(0);
                            skeletonHorseEntity.setPosition(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                            this.addEntity(skeletonHorseEntity);
                            this.addGlobalEntity(new LightningBoltEntity(this, blockPos.getX(), blockPos.getY(), blockPos.getZ(), true));
                        } else {
                            this.addGlobalEntity(new LightningBoltEntity(this, blockPos.getX(), blockPos.getY(), blockPos.getZ(), false));
                        }
                    }
                }

                this.profiler.swap("iceandsnow");
                if (this.random.nextInt(16) == 0) {
                    this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
                    int m = this.randomTickLCG >> 2;
                    BlockPos blockPos2 = this.getHeight(HeightMap.Type.MOTION_BLOCKING, new BlockPos(j + (m & 15), 0, k + (m >> 8 & 15)));
                    BlockPos blockPos3 = blockPos2.down();
                    Biome biome = this.getBiome(blockPos2);
                    if (biome.isFreezing(this, blockPos3)) {
                        this.setBlockState(blockPos3, Blocks.ICE.defaultState());
                    }

                    if (bl && biome.isSnowing(this, blockPos2)) {
                        this.setBlockState(blockPos2, Blocks.SNOW_LAYER.defaultState());
                    }

                    if (bl && this.getBiome(blockPos3).getPrecipitation() == Biome.Precipitation.RAIN) {
                        this.getBlockState(blockPos3).getBlock().randomPrecipitationTick(this, blockPos3);
                    }
                }

                this.profiler.swap("tickBlocks");
                if (i > 0) {
                    for (WorldChunkSection worldChunkSection : worldChunk.getSections()) {
                        if (worldChunkSection != WorldChunk.EMPTY && worldChunkSection.isRandomlyTicking()) {
                            for (int n = 0; n < i; n++) {
                                this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
                                int o = this.randomTickLCG >> 2;
                                int p = o & 15;
                                int q = o >> 8 & 15;
                                int r = o >> 16 & 15;
                                BlockState blockState = worldChunkSection.getBlockState(p, r, q);
                                FluidState fluidState = worldChunkSection.getFluidState(p, r, q);
                                this.profiler.push("randomTick");
                                if (blockState.ticksRandomly()) {
                                    blockState.randomTick(this, new BlockPos(p + j, r + worldChunkSection.getOffsetY(), q + k), this.random);
                                }

                                if (fluidState.ticksRandomly()) {
                                    fluidState.randomTick(this, new BlockPos(p + j, r + worldChunkSection.getOffsetY(), q + k), this.random);
                                }

                                this.profiler.pop();
                            }
                        }
                    }
                }
            }

            this.profiler.pop();
        }
    }

    protected BlockPos findLightningTarget(BlockPos blockPos) {
        BlockPos blockPos2 = this.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos);
        Box box = new Box(blockPos2, new BlockPos(blockPos2.getX(), this.getHeight(), blockPos2.getZ())).expand(3.0);
        List<LivingEntity> list = this.getEntitiesOfType(LivingEntity.class, box, new Predicate<LivingEntity>() {
            public boolean test(@Nullable LivingEntity livingEntity) {
                return livingEntity != null && livingEntity.isAlive() && ServerWorld.this.hasSkyAccess(livingEntity.getSourceBlockPos());
            }
        });
        if (!list.isEmpty()) {
            return list.get(this.random.nextInt(list.size())).getSourceBlockPos();
        }

        if (blockPos2.getY() == -1) {
            blockPos2 = blockPos2.up(2);
        }

        return blockPos2;
    }

    @Override
    public void tickEntities() {
        if (this.players.isEmpty()) {
            if (this.idleTimeout++ >= 300) {
                return;
            }
        } else {
            this.resetIdleTimeout();
        }

        this.dimension.tick();
        super.tickEntities();
    }

    @Override
    protected void tickPlayers() {
        super.tickPlayers();
        this.profiler.swap("players");

        for (int i = 0; i < this.players.size(); i++) {
            Entity entity = this.players.get(i);
            Entity entity2 = entity.getMount();
            if (entity2 != null) {
                if (!entity2.removed && entity2.hasPassenger(entity)) {
                    continue;
                }

                entity.stopRiding();
            }

            this.profiler.push("tick");
            if (!entity.removed) {
                try {
                    this.tickEntity(entity);
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Ticking player");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Player being ticked");
                    entity.populateCrashReport(crashReportCategory);
                    throw new CrashException(crashReport);
                }
            }

            this.profiler.pop();
            this.profiler.push("remove");
            if (entity.removed) {
                int j = entity.chunkX;
                int k = entity.chunkZ;
                if (entity.inChunk && this.isChunkLoaded(j, k, true)) {
                    this.getChunkAt(j, k).removeEntity(entity);
                }

                this.entities.remove(entity);
                this.notifyEntityRemoved(entity);
            }

            this.profiler.pop();
        }
    }

    public void resetIdleTimeout() {
        this.idleTimeout = 0;
    }

    public void doScheduledTicks() {
        if (this.data.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.blockTicks.tick();
            this.fluidTicks.tick();
        }
    }

    private void tickFluid(ScheduledTick<Fluid> scheduledTick) {
        FluidState fluidState = this.getFluidState(scheduledTick.pos);
        if (fluidState.getFluid() == scheduledTick.getType()) {
            fluidState.tick(this, scheduledTick.pos);
        }
    }

    private void tickBlock(ScheduledTick<Block> scheduledTick) {
        BlockState blockState = this.getBlockState(scheduledTick.pos);
        if (blockState.getBlock() == scheduledTick.getType()) {
            blockState.tick(this, scheduledTick.pos, this.random);
        }
    }

    @Override
    public void tickEntity(Entity entity, boolean bl) {
        if (!this.shouldSpawnAnimals() && (entity instanceof AnimalEntity || entity instanceof WaterMobEntity)) {
            entity.remove();
        }

        if (!this.shouldSpawnNpcs() && entity instanceof Npc) {
            entity.remove();
        }

        super.tickEntity(entity, bl);
    }

    private boolean shouldSpawnNpcs() {
        return this.server.shouldSpawnNpcs();
    }

    private boolean shouldSpawnAnimals() {
        return this.server.shouldSpawnAnimals();
    }

    @Override
    protected ChunkSource createChunkCache() {
        ChunkStorage chunkStorage = this.storage.getChunkStorage(this.dimension);
        return new ServerChunkCache(this, chunkStorage, this.dimension.createChunkGenerator(), this.server);
    }

    @Override
    public boolean canModify(PlayerEntity playerEntity, BlockPos blockPos) {
        return !this.server.isSpawnProtected(this, blockPos, playerEntity) && this.getWorldBorder().contains(blockPos);
    }

    @Override
    public void init(WorldSettings worldSettings) {
        if (!this.data.isInitialized()) {
            try {
                this.initSpawnPoint(worldSettings);
                if (this.data.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
                    this.initDebugWorld();
                }

                super.init(worldSettings);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Exception initializing level");

                try {
                    this.populateCrashReport(crashReport);
                } catch (Throwable var5) {
                }

                throw new CrashException(crashReport);
            }

            this.data.setInitialized(true);
        }
    }

    private void initDebugWorld() {
        this.data.setAllowStructures(false);
        this.data.setAllowCommands(true);
        this.data.setRaining(false);
        this.data.setThundering(false);
        this.data.setClearWeatherTime(1000000000);
        this.data.setTimeOfDay(6000L);
        this.data.setDefaultGameMode(GameMode.SPECTATOR);
        this.data.setHardcore(false);
        this.data.setDifficulty(Difficulty.PEACEFUL);
        this.data.setDifficultyLocked(true);
        this.getGameRules().set("doDaylightCycle", "false", this.server);
    }

    private void initSpawnPoint(WorldSettings worldSettings) {
        if (!this.dimension.hasSpawnPoint()) {
            this.data.setSpawnPoint(BlockPos.ORIGIN.up(this.chunkSource.getGenerator().getSpawnHeight()));
        } else if (this.data.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.data.setSpawnPoint(BlockPos.ORIGIN.up());
        } else {
            BiomeSource biomeSource = this.chunkSource.getGenerator().getBiomeSource();
            List<Biome> list = biomeSource.getBiomesForSpawnPoint();
            Random random = new Random(this.getSeed());
            BlockPos blockPos = biomeSource.findBiome(0, 0, 256, list, random);
            ChunkPos chunkPos = blockPos == null ? new ChunkPos(0, 0) : new ChunkPos(blockPos);
            if (blockPos == null) {
                LOGGER.warn("Unable to find spawn biome");
            }

            boolean bl = false;

            for (Block block : BlockTags.VALID_SPAWN.values()) {
                if (biomeSource.getSurfaceBlocks().contains(block.defaultState())) {
                    bl = true;
                    break;
                }
            }

            this.data.setSpawnPoint(chunkPos.getBlockPos().add(8, this.chunkSource.getGenerator().getSpawnHeight(), 8));
            int i = 0;
            int j = 0;
            int k = 0;
            int l = -1;
            int m = 32;

            for (int n = 0; n < 1024; n++) {
                if (i > -16 && i <= 16 && j > -16 && j <= 16) {
                    BlockPos blockPos2 = this.dimension.findValidSpawnPoint(new ChunkPos(chunkPos.x + i, chunkPos.z + j), bl);
                    if (blockPos2 != null) {
                        this.data.setSpawnPoint(blockPos2);
                        break;
                    }
                }

                if (i == j || i < 0 && i == -j || i > 0 && i == 1 - j) {
                    int o = k;
                    k = -l;
                    l = o;
                }

                i += k;
                j += l;
            }

            if (worldSettings.generateBonusChest()) {
                this.placeBonusChest();
            }
        }
    }

    protected void placeBonusChest() {
        BonusChestFeature bonusChestFeature = new BonusChestFeature();

        for (int i = 0; i < 10; i++) {
            int j = this.data.getSpawnX() + this.random.nextInt(6) - this.random.nextInt(6);
            int k = this.data.getSpawnZ() + this.random.nextInt(6) - this.random.nextInt(6);
            BlockPos blockPos = this.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(j, 0, k)).up();
            if (bonusChestFeature.place(
                this, (ChunkGenerator<? extends ChunkGeneratorSettings>)this.chunkSource.getGenerator(), this.random, blockPos, Configuration.NONE
            )) {
                break;
            }
        }
    }

    @Nullable
    public BlockPos getForcedSpawnPoint() {
        return this.dimension.getForcedSpawnPoint();
    }

    public void save(boolean bl, @Nullable ProgressListener progressListener) throws SessionLockException {
        ServerChunkCache serverChunkCache = this.getChunkSource();
        if (serverChunkCache.shouldSave()) {
            if (progressListener != null) {
                progressListener.progressStartNoAbort(new LiteralText("Saving level"));
            }

            this.saveData();
            if (progressListener != null) {
                progressListener.progressStage(new LiteralText("Saving chunks"));
            }

            serverChunkCache.save(bl);

            for (WorldChunk worldChunk : Lists.newArrayList(serverChunkCache.getLoadedChunks())) {
                if (worldChunk != null && !this.chunkMap.hasChunk(worldChunk.chunkX, worldChunk.chunkZ)) {
                    serverChunkCache.unloadChunk(worldChunk);
                }
            }
        }
    }

    public void flushChunks() {
        ServerChunkCache serverChunkCache = this.getChunkSource();
        if (serverChunkCache.shouldSave()) {
            serverChunkCache.flush();
        }
    }

    protected void saveData() throws SessionLockException {
        this.checkSessionLock();

        for (ServerWorld serverWorld : this.server.worlds) {
            if (serverWorld instanceof ReadOnlyServerWorld) {
                ((ReadOnlyServerWorld)serverWorld).saveDimensionData();
            }
        }

        this.data.setBorderSize(this.getWorldBorder().getLerpSize());
        this.data.setBorderCenterX(this.getWorldBorder().getCenterX());
        this.data.setBorderCenterZ(this.getWorldBorder().getCenterZ());
        this.data.setBorderSafeZone(this.getWorldBorder().getSafeZone());
        this.data.setBorderDamagePerBlock(this.getWorldBorder().getDamagePerBlock());
        this.data.setBorderWarningBlocks(this.getWorldBorder().getWarningDistance());
        this.data.setBorderWarningTime(this.getWorldBorder().getWarningTime());
        this.data.setBorderSizeLerpTarget(this.getWorldBorder().getSizeLerpTarget());
        this.data.setBorderSizeLerpTime(this.getWorldBorder().getLerpTime());
        this.data.setCustomBossEvents(this.server.getCustomBossEvents().toNbt());
        this.storage.saveData(this.data, this.server.getPlayerManager().getSingleplayerData());
        this.savedDataStorage.save();
    }

    @Override
    public boolean addEntity(Entity entity) {
        return this.canAddEntity(entity) ? super.addEntity(entity) : false;
    }

    @Override
    public void loadEntities(Collection<Entity> collection) {
        for (Entity entity : Lists.newArrayList(collection)) {
            if (this.canAddEntity(entity)) {
                this.entities.add(entity);
                this.notifyEntityAdded(entity);
            }
        }
    }

    private boolean canAddEntity(Entity entity) {
        if (entity.removed) {
            LOGGER.warn("Tried to add entity {} but it was marked as removed already", EntityType.getKey(entity.getType()));
            return false;
        }

        UUID uUID = entity.getUuid();
        if (this.entitiesByUuid.containsKey(uUID)) {
            Entity entity2 = this.entitiesByUuid.get(uUID);
            if (this.entitiesToRemove.contains(entity2)) {
                this.entitiesToRemove.remove(entity2);
            } else {
                if (!(entity instanceof PlayerEntity)) {
                    LOGGER.warn("Keeping entity {} that already exists with UUID {}", EntityType.getKey(entity2.getType()), uUID.toString());
                    return false;
                }

                LOGGER.warn("Force-added player with duplicate UUID {}", uUID.toString());
            }

            this.removeEntityNow(entity2);
        }

        return true;
    }

    @Override
    protected void notifyEntityAdded(Entity entity) {
        super.notifyEntityAdded(entity);
        this.entitiesById.put(entity.getNetworkId(), entity);
        this.entitiesByUuid.put(entity.getUuid(), entity);
        Entity[] entitys = entity.getParts();
        if (entitys != null) {
            for (Entity entity2 : entitys) {
                this.entitiesById.put(entity2.getNetworkId(), entity2);
            }
        }
    }

    @Override
    protected void notifyEntityRemoved(Entity entity) {
        super.notifyEntityRemoved(entity);
        this.entitiesById.remove(entity.getNetworkId());
        this.entitiesByUuid.remove(entity.getUuid());
        Entity[] entitys = entity.getParts();
        if (entitys != null) {
            for (Entity entity2 : entitys) {
                this.entitiesById.remove(entity2.getNetworkId());
            }
        }
    }

    @Override
    public boolean addGlobalEntity(Entity entity) {
        if (super.addGlobalEntity(entity)) {
            this.server
                .getPlayerManager()
                .sendPacket(null, entity.x, entity.y, entity.z, 512.0, this.dimension.getType().getId(), new AddGlobalEntityS2CPacket(entity));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void doEntityEvent(Entity entity, byte b) {
        this.getEntityMap().sendPacketToAll(entity, new EntityEventS2CPacket(entity, b));
    }

    public ServerChunkCache getChunkSource() {
        return (ServerChunkCache)super.getChunkSource();
    }

    @Override
    public Explosion explode(@Nullable Entity entity, double d, double e, double f, float g, boolean bl, boolean bl2) {
        Explosion explosion = new Explosion(this, entity, d, e, f, g, bl, bl2);
        explosion.damageEntities();
        explosion.damageBlocks(false);
        if (!bl2) {
            explosion.clearDamagedBlocks();
        }

        for (PlayerEntity playerEntity : this.players) {
            if (playerEntity.squaredDistanceTo(d, e, f) < 4096.0) {
                ((ServerPlayerEntity)playerEntity)
                    .networkHandler
                    .sendPacket(new ExplosionS2CPacket(d, e, f, g, explosion.getDamagedBlocks(), explosion.getDamagedPlayers().get(playerEntity)));
            }
        }

        return explosion;
    }

    @Override
    public void addBlockEvent(BlockPos blockPos, Block block, int i, int j) {
        BlockEvent blockEvent = new BlockEvent(blockPos, block, i, j);

        for (BlockEvent blockEvent2 : this.blockEvents[this.nextBlockEventQueueIndex]) {
            if (blockEvent2.equals(blockEvent)) {
                return;
            }
        }

        this.blockEvents[this.nextBlockEventQueueIndex].add(blockEvent);
    }

    private void doBlockEvents() {
        while (!this.blockEvents[this.nextBlockEventQueueIndex].isEmpty()) {
            int i = this.nextBlockEventQueueIndex;
            this.nextBlockEventQueueIndex ^= 1;

            for (BlockEvent blockEvent : this.blockEvents[i]) {
                if (this.doBlockEvent(blockEvent)) {
                    this.server
                        .getPlayerManager()
                        .sendPacket(
                            null,
                            blockEvent.getPos().getX(),
                            blockEvent.getPos().getY(),
                            blockEvent.getPos().getZ(),
                            64.0,
                            this.dimension.getType().getId(),
                            new BlockEventS2CPacket(blockEvent.getPos(), blockEvent.getBlock(), blockEvent.getData(), blockEvent.getType())
                        );
                }
            }

            this.blockEvents[i].clear();
        }
    }

    private boolean doBlockEvent(BlockEvent blockEvent) {
        BlockState blockState = this.getBlockState(blockEvent.getPos());
        return blockState.getBlock() == blockEvent.getBlock()
            ? blockState.doEvent(this, blockEvent.getPos(), blockEvent.getData(), blockEvent.getType())
            : false;
    }

    @Override
    public void close() {
        this.storage.forceSave();
        super.close();
    }

    @Override
    protected void tickWeather() {
        boolean bl = this.isRaining();
        super.tickWeather();
        if (this.prevRain != this.rain) {
            this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(7, this.rain), this.dimension.getType().getId());
        }

        if (this.prevThunder != this.thunder) {
            this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(8, this.thunder), this.dimension.getType().getId());
        }

        if (bl != this.isRaining()) {
            if (bl) {
                this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(2, 0.0F));
            } else {
                this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(1, 0.0F));
            }

            this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(7, this.rain));
            this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(8, this.thunder));
        }
    }

    public ServerTickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    public ServerTickList<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    @Nonnull
    @Override
    public MinecraftServer getServer() {
        return this.server;
    }

    public EntityMap getEntityMap() {
        return this.entityMap;
    }

    public ChunkMap getChunkMap() {
        return this.chunkMap;
    }

    public PortalForcer getPortalForcer() {
        return this.portalForcer;
    }

    public StructureManager getStructureManager() {
        return this.storage.getStructureManager();
    }

    public <T extends ParticleOptions> int addParticle(T particleOptions, double d, double e, double f, int i, double g, double h, double j, double k) {
        ParticleS2CPacket particleS2CPacket = new ParticleS2CPacket(
            particleOptions, false, (float)d, (float)e, (float)f, (float)g, (float)h, (float)j, (float)k, i
        );
        int l = 0;

        for (int m = 0; m < this.players.size(); m++) {
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)this.players.get(m);
            if (this.sendParticlePacket(serverPlayerEntity, false, d, e, f, particleS2CPacket)) {
                l++;
            }
        }

        return l;
    }

    public <T extends ParticleOptions> boolean addParticle(
        ServerPlayerEntity serverPlayerEntity, T particleOptions, boolean bl, double d, double e, double f, int i, double g, double h, double j, double k
    ) {
        Packet<?> packet = new ParticleS2CPacket(particleOptions, bl, (float)d, (float)e, (float)f, (float)g, (float)h, (float)j, (float)k, i);
        return this.sendParticlePacket(serverPlayerEntity, bl, d, e, f, packet);
    }

    private boolean sendParticlePacket(ServerPlayerEntity serverPlayerEntity, boolean bl, double d, double e, double f, Packet<?> packet) {
        if (serverPlayerEntity.getServerWorld() != this) {
            return false;
        }

        BlockPos blockPos = serverPlayerEntity.getSourceBlockPos();
        double g = blockPos.squaredDistanceTo(d, e, f);
        if (!(g <= 1024.0) && (!bl || !(g <= 262144.0))) {
            return false;
        }

        serverPlayerEntity.networkHandler.sendPacket(packet);
        return true;
    }

    @Nullable
    public Entity getEntity(UUID uUID) {
        return this.entitiesByUuid.get(uUID);
    }

    @Override
    public ListenableFuture<Object> executeTask(Runnable runnable) {
        return this.server.executeTask(runnable);
    }

    @Override
    public boolean isOnSameThread() {
        return this.server.isOnSameThread();
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(String string, BlockPos blockPos, boolean bl, int i) {
        return this.getChunkSource().findNearestStructure(this, string, blockPos, bl, i);
    }

    @Override
    public CraftingManager getCraftingManager() {
        return this.server.getCraftingManager();
    }

    @Override
    public TagManager getTagManager() {
        return this.server.getTags();
    }

    static class BlockEventQueue extends ArrayList<BlockEvent> {
        private BlockEventQueue() {
        }
    }
}

