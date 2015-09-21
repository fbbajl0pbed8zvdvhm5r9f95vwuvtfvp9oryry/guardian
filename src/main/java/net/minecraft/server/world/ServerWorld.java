package net.minecraft.server.world;

import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.passive.Npc;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseType;
import net.minecraft.entity.living.mob.water.WaterMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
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
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.feature.BonusChestFeature;
import net.minecraft.world.gen.structure.LootEntry;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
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
    private final Set<ScheduledTick> scheduledTicks = Sets.newHashSet();
    private final TreeSet<ScheduledTick> scheduledTicksInOrder = new TreeSet<>();
    private final Map<UUID, Entity> entitiesByUuid = Maps.newHashMap();
    public boolean savingDisabled;
    private boolean allPlayersSleeping;
    private int idleTimeout;
    private final PortalForcer portalForcer;
    private final NaturalSpawner naturalSpawner = new NaturalSpawner();
    protected final VillageSiege villageSiege = new VillageSiege(this);
    private ServerWorld.BlockEventQueue[] blockEvents = new ServerWorld.BlockEventQueue[]{new ServerWorld.BlockEventQueue(), new ServerWorld.BlockEventQueue()};
    private int nextBlockEventQueueIndex;
    private static final List<LootEntry> BONUS_CHEST_LOOT_ENTRIES = Lists.newArrayList(
        new LootEntry(Items.STICK, 0, 1, 3, 10),
        new LootEntry(Item.byBlock(Blocks.PLANKS), 0, 1, 3, 10),
        new LootEntry(Item.byBlock(Blocks.LOG), 0, 1, 3, 10),
        new LootEntry(Items.STONE_AXE, 0, 1, 1, 3),
        new LootEntry(Items.WOODEN_AXE, 0, 1, 1, 5),
        new LootEntry(Items.STONE_PICKAXE, 0, 1, 1, 3),
        new LootEntry(Items.WOODEN_PICKAXE, 0, 1, 1, 5),
        new LootEntry(Items.APPLE, 0, 2, 3, 5),
        new LootEntry(Items.BREAD, 0, 2, 3, 3),
        new LootEntry(Item.byBlock(Blocks.LOG2), 0, 1, 3, 10)
    );
    private List<ScheduledTick> scheduledTicksThisTick = Lists.newArrayList();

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
    public World load() {
        this.savedDataStorage = new SavedDataStorage(this.storage);
        String string = SavedVillageData.getId(this.dimension);
        SavedVillageData savedVillageData = (SavedVillageData)this.savedDataStorage.load(SavedVillageData.class, string);
        if (savedVillageData == null) {
            this.villages = new SavedVillageData(this);
            this.savedDataStorage.set(string, this.villages);
        } else {
            this.villages = savedVillageData;
            this.villages.setWorld(this);
        }

        this.scoreboard = new ServerScoreboard(this.server);
        SavedScoreboardData savedScoreboardData = (SavedScoreboardData)this.savedDataStorage.load(SavedScoreboardData.class, "scoreboard");
        if (savedScoreboardData == null) {
            savedScoreboardData = new SavedScoreboardData();
            this.savedDataStorage.set("scoreboard", savedScoreboardData);
        }

        savedScoreboardData.setScoreboard(this.scoreboard);
        ((ServerScoreboard)this.scoreboard).setSavedData(savedScoreboardData);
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

        this.dimension.getBiomeSource().tick();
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
        this.doScheduledTicks(false);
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

    public Biome.SpawnEntry pickSpawnEntry(MobCategory mobCategory, BlockPos blockPos) {
        List<Biome.SpawnEntry> list = this.getChunkSource().getSpawnEntries(mobCategory, blockPos);
        return list != null && !list.isEmpty() ? WeightedPicker.pick(this.random, list) : null;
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

    protected void wakeSleepingPlayers() {
        this.allPlayersSleeping = false;

        for (PlayerEntity playerEntity : this.players) {
            if (playerEntity.isSleeping()) {
                playerEntity.wakeUp(false, false, true);
            }
        }

        this.clearWeather();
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

        while (this.getTopBlockState(new BlockPos(i, 0, j)).getMaterial() == Material.AIR) {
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
    protected boolean isChunkLoadedAt(int i, int j, boolean bl) {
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
                        if (this.random.nextDouble() < localDifficulty.get() * 0.05) {
                            HorseBaseEntity horseBaseEntity = new HorseBaseEntity(this);
                            horseBaseEntity.setType(HorseType.SKELETON);
                            horseBaseEntity.setSkeletonTrap(true);
                            horseBaseEntity.setBreedingAge(0);
                            horseBaseEntity.setPosition(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                            this.addEntity(horseBaseEntity);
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
                    BlockPos blockPos2 = this.getPrecipitationHeight(new BlockPos(j + (m & 15), 0, k + (m >> 8 & 15)));
                    BlockPos blockPos3 = blockPos2.down();
                    if (this.canFreezeNaturally(blockPos3)) {
                        this.setBlockState(blockPos3, Blocks.ICE.defaultState());
                    }

                    if (bl && this.canSnowFall(blockPos2, true)) {
                        this.setBlockState(blockPos2, Blocks.SNOW_LAYER.defaultState());
                    }

                    if (bl && this.getBiome(blockPos3).isRainy()) {
                        this.getBlockState(blockPos3).getBlock().randomPrecipitationTick(this, blockPos3);
                    }
                }

                this.profiler.swap("tickBlocks");
                if (i > 0) {
                    for (WorldChunkSection worldChunkSection : worldChunk.getSections()) {
                        if (worldChunkSection != WorldChunk.EMPTY && worldChunkSection.hasRandomTickingBlocks()) {
                            for (int p = 0; p < i; p++) {
                                this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
                                int q = this.randomTickLCG >> 2;
                                int r = q & 15;
                                int s = q >> 8 & 15;
                                int t = q >> 16 & 15;
                                BlockState blockState = worldChunkSection.getBlockState(r, t, s);
                                Block block = blockState.getBlock();
                                this.profiler.push("randomTick");
                                if (block.ticksRandomly()) {
                                    block.randomTick(this, new BlockPos(r + j, t + worldChunkSection.getOffsetY(), s + k), blockState, this.random);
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
        BlockPos blockPos2 = this.getPrecipitationHeight(blockPos);
        Box box = new Box(blockPos2, new BlockPos(blockPos2.getX(), this.getHeight(), blockPos2.getZ())).grown(3.0, 3.0, 3.0);
        List<LivingEntity> list = this.getEntitiesOfType(LivingEntity.class, box, new Predicate<LivingEntity>() {
            public boolean apply(LivingEntity livingEntity) {
                return livingEntity != null && livingEntity.isAlive() && ServerWorld.this.hasSkyAccess(livingEntity.getCommandSourceBlockPos());
            }
        });
        if (!list.isEmpty()) {
            return list.get(this.random.nextInt(list.size())).getCommandSourceBlockPos();
        }

        if (blockPos2.getY() == -1) {
            blockPos2 = blockPos2.up(2);
        }

        return blockPos2;
    }

    @Override
    public boolean willTickThisTick(BlockPos blockPos, Block block) {
        ScheduledTick scheduledTick = new ScheduledTick(blockPos, block);
        return this.scheduledTicksThisTick.contains(scheduledTick);
    }

    @Override
    public boolean hasScheduledTick(BlockPos blockPos, Block block) {
        ScheduledTick scheduledTick = new ScheduledTick(blockPos, block);
        return this.scheduledTicks.contains(scheduledTick);
    }

    @Override
    public void scheduleTick(BlockPos blockPos, Block block, int i) {
        this.scheduleTick(blockPos, block, i, 0);
    }

    @Override
    public void scheduleTick(BlockPos blockPos, Block block, int i, int j) {
        if (blockPos instanceof BlockPos.Mutable || blockPos instanceof BlockPos.PooledMutable) {
            blockPos = new BlockPos(blockPos);
            LogManager.getLogger().warn("Tried to assign a mutable BlockPos to tick data...", new Error(blockPos.getClass().toString()));
        }

        int k = 0;
        Material material = block.defaultState().getMaterial();
        if (this.doTicksImmediately && material != Material.AIR) {
            if (block.acceptsImmediateTicks()) {
                int var8 = 8;
                if (this.isAreaLoaded(blockPos.add(-var8, -var8, -var8), blockPos.add(var8, var8, var8))) {
                    BlockState blockState = this.getBlockState(blockPos);
                    if (blockState.getMaterial() != Material.AIR && blockState.getBlock() == block) {
                        blockState.getBlock().tick(this, blockPos, blockState, this.random);
                    }
                }

                return;
            }

            i = 1;
        }

        ScheduledTick scheduledTick = new ScheduledTick(blockPos, block);
        if (this.isAreaLoaded(blockPos.add(-k, -k, -k), blockPos.add(k, k, k))) {
            if (material != Material.AIR) {
                scheduledTick.setTime(i + this.data.getTime());
                scheduledTick.setPriority(j);
            }

            if (!this.scheduledTicks.contains(scheduledTick)) {
                this.scheduledTicks.add(scheduledTick);
                this.scheduledTicksInOrder.add(scheduledTick);
            }
        }
    }

    @Override
    public void loadScheduledTick(BlockPos blockPos, Block block, int i, int j) {
        if (blockPos instanceof BlockPos.Mutable || blockPos instanceof BlockPos.PooledMutable) {
            blockPos = new BlockPos(blockPos);
            LogManager.getLogger().warn("Tried to assign a mutable BlockPos to tick data...", new Error(blockPos.getClass().toString()));
        }

        ScheduledTick scheduledTick = new ScheduledTick(blockPos, block);
        scheduledTick.setPriority(j);
        Material material = block.defaultState().getMaterial();
        if (material != Material.AIR) {
            scheduledTick.setTime(i + this.data.getTime());
        }

        if (!this.scheduledTicks.contains(scheduledTick)) {
            this.scheduledTicks.add(scheduledTick);
            this.scheduledTicksInOrder.add(scheduledTick);
        }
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
            if (entity.vehicle != null) {
                if (!entity.vehicle.removed && entity.vehicle.rider == entity) {
                    continue;
                }

                entity.vehicle.rider = null;
                entity.vehicle = null;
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
                if (entity.inChunk && this.isChunkLoadedAt(j, k, true)) {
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

    @Override
    public boolean doScheduledTicks(boolean bl) {
        if (this.data.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            return false;
        }

        int i = this.scheduledTicksInOrder.size();
        if (i != this.scheduledTicks.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        }

        if (i > 1000) {
            i = 1000;
        }

        this.profiler.push("cleaning");

        for (int j = 0; j < i; j++) {
            ScheduledTick scheduledTick = this.scheduledTicksInOrder.first();
            if (!bl && scheduledTick.time > this.data.getTime()) {
                break;
            }

            this.scheduledTicksInOrder.remove(scheduledTick);
            this.scheduledTicks.remove(scheduledTick);
            this.scheduledTicksThisTick.add(scheduledTick);
        }

        this.profiler.pop();
        this.profiler.push("ticking");
        Iterator<ScheduledTick> iterator = this.scheduledTicksThisTick.iterator();

        while (iterator.hasNext()) {
            ScheduledTick scheduledTick2 = iterator.next();
            iterator.remove();
            int k = 0;
            if (this.isAreaLoaded(scheduledTick2.pos.add(-k, -k, -k), scheduledTick2.pos.add(k, k, k))) {
                BlockState blockState = this.getBlockState(scheduledTick2.pos);
                if (blockState.getMaterial() != Material.AIR && Block.areEqual(blockState.getBlock(), scheduledTick2.getBlock())) {
                    try {
                        blockState.getBlock().tick(this, scheduledTick2.pos, blockState, this.random);
                    } catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.of(throwable, "Exception while ticking a block");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Block being ticked");
                        CrashReportCategory.addBlockDetails(crashReportCategory, scheduledTick2.pos, blockState);
                        throw new CrashException(crashReport);
                    }
                }
            } else {
                this.scheduleTick(scheduledTick2.pos, scheduledTick2.getBlock(), 0);
            }
        }

        this.profiler.pop();
        this.scheduledTicksThisTick.clear();
        return !this.scheduledTicksInOrder.isEmpty();
    }

    @Override
    public List<ScheduledTick> getScheduledTicks(WorldChunk worldChunk, boolean bl) {
        ChunkPos chunkPos = worldChunk.getPos();
        int i = (chunkPos.x << 4) - 2;
        int j = i + 16 + 2;
        int k = (chunkPos.z << 4) - 2;
        int l = k + 16 + 2;
        return this.getScheduledTicks(new StructureBox(i, 0, k, j, 256, l), bl);
    }

    @Override
    public List<ScheduledTick> getScheduledTicks(StructureBox structureBox, boolean bl) {
        List<ScheduledTick> list = null;

        for (int i = 0; i < 2; i++) {
            Iterator<ScheduledTick> iterator;
            if (i == 0) {
                iterator = this.scheduledTicksInOrder.iterator();
            } else {
                iterator = this.scheduledTicksThisTick.iterator();
            }

            while (iterator.hasNext()) {
                ScheduledTick scheduledTick = iterator.next();
                BlockPos blockPos = scheduledTick.pos;
                if (blockPos.getX() >= structureBox.minX
                    && blockPos.getX() < structureBox.maxX
                    && blockPos.getZ() >= structureBox.minZ
                    && blockPos.getZ() < structureBox.maxZ) {
                    if (bl) {
                        if (i == 0) {
                            this.scheduledTicks.remove(scheduledTick);
                        }

                        iterator.remove();
                    }

                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(scheduledTick);
                }
            }
        }

        return list;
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
        return new ServerChunkCache(this, chunkStorage, this.dimension.createChunkGenerator());
    }

    public List<BlockEntity> getBlockEntities(int i, int j, int k, int l, int m, int n) {
        List<BlockEntity> list = Lists.newArrayList();

        for (int o = 0; o < this.blockEntities.size(); o++) {
            BlockEntity blockEntity = this.blockEntities.get(o);
            BlockPos blockPos = blockEntity.getPos();
            if (blockPos.getX() >= i && blockPos.getY() >= j && blockPos.getZ() >= k && blockPos.getX() < l && blockPos.getY() < m && blockPos.getZ() < n) {
                list.add(blockEntity);
            }
        }

        return list;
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
        this.data.setDefaultGameMode(WorldSettings.GameMode.SPECTATOR);
        this.data.setHardcore(false);
        this.data.setDifficulty(Difficulty.PEACEFUL);
        this.data.setDifficultyLocked(true);
        this.getGameRules().set("doDaylightCycle", "false");
    }

    private void initSpawnPoint(WorldSettings worldSettings) {
        if (!this.dimension.hasSpawnPoint()) {
            this.data.setSpawnPoint(BlockPos.ORIGIN.up(this.dimension.getMinSpawnY()));
        } else if (this.data.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.data.setSpawnPoint(BlockPos.ORIGIN.up());
        } else {
            this.searchingSpawnPoint = true;
            BiomeSource biomeSource = this.dimension.getBiomeSource();
            List<Biome> list = biomeSource.getBiomesForSpawnPoint();
            Random random = new Random(this.getSeed());
            BlockPos blockPos = biomeSource.findBiome(0, 0, 256, list, random);
            int i = 0;
            int j = this.dimension.getMinSpawnY();
            int k = 0;
            if (blockPos != null) {
                i = blockPos.getX();
                k = blockPos.getZ();
            } else {
                LOGGER.warn("Unable to find spawn biome");
            }

            int l = 0;

            while (!this.dimension.isValidSpawnPoint(i, k)) {
                i += random.nextInt(64) - random.nextInt(64);
                k += random.nextInt(64) - random.nextInt(64);
                if (++l == 1000) {
                    break;
                }
            }

            this.data.setSpawnPoint(new BlockPos(i, j, k));
            this.searchingSpawnPoint = false;
            if (worldSettings.generateBonusChest()) {
                this.placeBonusChest();
            }
        }
    }

    protected void placeBonusChest() {
        BonusChestFeature bonusChestFeature = new BonusChestFeature(BONUS_CHEST_LOOT_ENTRIES, 10);

        for (int i = 0; i < 10; i++) {
            int j = this.data.getSpawnX() + this.random.nextInt(6) - this.random.nextInt(6);
            int k = this.data.getSpawnZ() + this.random.nextInt(6) - this.random.nextInt(6);
            BlockPos blockPos = this.getSurfaceHeight(new BlockPos(j, 0, k)).up();
            if (bonusChestFeature.place(this, this.random, blockPos)) {
                break;
            }
        }
    }

    public BlockPos getForcedSpawnPoint() {
        return this.dimension.getForcedSpawnPoint();
    }

    public void save(boolean bl, ProgressListener progressListener) throws SessionLockException {
        ServerChunkCache serverChunkCache = this.getChunkSource();
        if (serverChunkCache.shouldSave()) {
            if (progressListener != null) {
                progressListener.progressStartNoAbort("Saving level");
            }

            this.saveData();
            if (progressListener != null) {
                progressListener.progressStage("Saving chunks");
            }

            serverChunkCache.save(bl);

            for (WorldChunk worldChunk : Lists.newArrayList(serverChunkCache.getLoadedChunks())) {
                if (worldChunk != null && !this.chunkMap.hasChunk(worldChunk.chunkX, worldChunk.chunkZ)) {
                    serverChunkCache.unloadChunk(worldChunk.chunkX, worldChunk.chunkZ);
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
            LOGGER.warn("Tried to add entity " + Entities.getKey(entity) + " but it was marked as removed already");
            return false;
        }

        UUID uUID = entity.getUuid();
        if (this.entitiesByUuid.containsKey(uUID)) {
            Entity entity2 = this.entitiesByUuid.get(uUID);
            if (this.entitiesToRemove.contains(entity2)) {
                LOGGER.warn("Tried to add entity " + Entities.getKey(entity2) + " with pending removal and duplicate UUID " + uUID.toString());
                this.entitiesToRemove.remove(entity2);
            } else {
                if (!(entity instanceof PlayerEntity)) {
                    LOGGER.warn("Keeping entity " + Entities.getKey(entity2) + " that already exists with UUID " + uUID.toString());
                    return false;
                }

                LOGGER.warn("Force-added player with duplicate UUID " + uUID.toString());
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
            for (int i = 0; i < entitys.length; i++) {
                this.entitiesById.put(entitys[i].getNetworkId(), entitys[i]);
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
            for (int i = 0; i < entitys.length; i++) {
                this.entitiesById.remove(entitys[i].getNetworkId());
            }
        }
    }

    @Override
    public boolean addGlobalEntity(Entity entity) {
        if (super.addGlobalEntity(entity)) {
            this.server
                .getPlayerManager()
                .sendPacket(entity.x, entity.y, entity.z, 512.0, this.dimension.getType().getId(), new AddGlobalEntityS2CPacket(entity));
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
    public Explosion explode(Entity entity, double d, double e, double f, float g, boolean bl, boolean bl2) {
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
                            blockEvent.getPos().getX(),
                            blockEvent.getPos().getY(),
                            blockEvent.getPos().getZ(),
                            64.0,
                            this.dimension.getType().getId(),
                            new BlockEventS2CPacket(blockEvent.getPos(), blockEvent.getBlock(), blockEvent.getType(), blockEvent.getData())
                        );
                }
            }

            this.blockEvents[i].clear();
        }
    }

    private boolean doBlockEvent(BlockEvent blockEvent) {
        BlockState blockState = this.getBlockState(blockEvent.getPos());
        return blockState.getBlock() == blockEvent.getBlock()
            ? blockState.getBlock().doEvent(this, blockEvent.getPos(), blockState, blockEvent.getType(), blockEvent.getData())
            : false;
    }

    public void forceSave() {
        this.storage.forceSave();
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

    public void addParticle(ParticleType particleType, double d, double e, double f, int i, double g, double h, double j, double k, int... is) {
        this.addParticle(particleType, false, d, e, f, i, g, h, j, k, is);
    }

    public void addParticle(ParticleType particleType, boolean bl, double d, double e, double f, int i, double g, double h, double j, double k, int... is) {
        Packet packet = new ParticleS2CPacket(particleType, bl, (float)d, (float)e, (float)f, (float)g, (float)h, (float)j, (float)k, i, is);

        for (int l = 0; l < this.players.size(); l++) {
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)this.players.get(l);
            this.sendParticlePacket(serverPlayerEntity, bl, d, e, f, packet);
        }
    }

    public void addParticle(
        ServerPlayerEntity serverPlayerEntity,
        ParticleType particleType,
        boolean bl,
        double d,
        double e,
        double f,
        int i,
        double g,
        double h,
        double j,
        double k,
        int... is
    ) {
        Packet packet = new ParticleS2CPacket(particleType, bl, (float)d, (float)e, (float)f, (float)g, (float)h, (float)j, (float)k, i, is);
        this.sendParticlePacket(serverPlayerEntity, bl, d, e, f, packet);
    }

    private void sendParticlePacket(ServerPlayerEntity serverPlayerEntity, boolean bl, double d, double e, double f, Packet packet) {
        BlockPos blockPos = serverPlayerEntity.getCommandSourceBlockPos();
        double g = blockPos.squaredDistanceTo(d, e, f);
        if (g <= 1024.0 || bl && g <= 262144.0) {
            serverPlayerEntity.networkHandler.sendPacket(packet);
        }
    }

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

    static class BlockEventQueue extends ArrayList<BlockEvent> {
        private BlockEventQueue() {
        }
    }
}

