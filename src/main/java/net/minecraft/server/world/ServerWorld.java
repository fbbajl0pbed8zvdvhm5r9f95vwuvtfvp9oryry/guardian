package net.minecraft.server.world;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.passive.Npc;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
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
import net.minecraft.server.EntityMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.scoreboard.ServerScoreboard;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.server.world.tick.ScheduledTick;
import net.minecraft.server.world.tick.ServerTickList;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.TagManager;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_21270082;
import net.minecraft.unmapped.C_27121018;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.BonusChestFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.saveddata.SavedDataDirtyMarker;
import net.minecraft.world.storage.DimensionDataStorage;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import net.minecraft.world.village.SavedVillageData;
import net.minecraft.world.village.VillageSiege;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerWorld extends World {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftServer server;
    private final EntityMap entityMap;
    private final Map<UUID, Entity> entitiesByUuid = Maps.newHashMap();
    public boolean savingDisabled;
    private boolean allPlayersSleeping;
    private int idleTimeout;
    private final PortalForcer portalForcer;
    private final ServerTickList<Block> blockTicks = new ServerTickList<>(
        this, block -> block == null || block.defaultState().isAir(), Registry.BLOCK::getKey, Registry.BLOCK::getOrDefault, this::tickBlock
    );
    private final ServerTickList<Fluid> fluidTicks = new ServerTickList<>(
        this, fluid -> fluid == null || fluid == Fluids.EMPTY, Registry.FLUID::getKey, Registry.FLUID::getOrDefault, this::tickFluid
    );
    protected final VillageSiege villageSiege = new VillageSiege(this);
    private final ObjectLinkedOpenHashSet<BlockEvent> blockEvents = new ObjectLinkedOpenHashSet<>();
    private boolean ticking;

    public ServerWorld(
        MinecraftServer minecraftServer,
        Executor executor,
        WorldStorage worldStorage,
        DimensionDataStorage dimensionDataStorage,
        WorldData worldData,
        DimensionType dimensionType,
        C_74621486 c_74621486,
        C_27121018 c_27121018
    ) {
        super(
            worldStorage,
            dimensionDataStorage,
            worldData,
            dimensionType,
            (world, dimension) -> new ServerChunkCache(
                world,
                worldStorage.getChunkStorage(dimension),
                executor,
                dimension.createChunkGenerator(),
                minecraftServer.getPlayerManager().getChunkViewDistance(),
                c_27121018
            ),
            c_74621486,
            false
        );
        this.server = minecraftServer;
        this.entityMap = new EntityMap(this);
        this.portalForcer = new PortalForcer(this);
        this.initAmbientDarkness();
        this.initWeather();
        this.getWorldBorder().setMaxSize(minecraftServer.getMaxWorldSize());
    }

    public ServerWorld init() {
        String string = C_21270082.m_77643061(this.dimension);
        C_21270082 c_21270082 = this.loadSavedData(this.dimension.getType(), C_21270082::new, string);
        if (c_21270082 == null) {
            this.f_85613996 = new C_21270082(this);
            this.setSavedData(this.dimension.getType(), string, this.f_85613996);
        } else {
            this.f_85613996 = c_21270082;
            this.f_85613996.m_38999557(this);
        }

        String string2 = SavedVillageData.getId(this.dimension);
        SavedVillageData savedVillageData = this.loadSavedData(DimensionType.OVERWORLD, SavedVillageData::new, string2);
        if (savedVillageData == null) {
            this.villages = new SavedVillageData(this);
            this.setSavedData(DimensionType.OVERWORLD, string2, this.villages);
        } else {
            this.villages = savedVillageData;
            this.villages.setWorld(this);
        }

        this.villages.m_39980271();
        SavedScoreboardData savedScoreboardData = this.loadSavedData(DimensionType.OVERWORLD, SavedScoreboardData::new, "scoreboard");
        if (savedScoreboardData == null) {
            savedScoreboardData = new SavedScoreboardData();
            this.setSavedData(DimensionType.OVERWORLD, "scoreboard", savedScoreboardData);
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
    public void tick(BooleanSupplier booleanSupplier) {
        this.ticking = true;
        super.tick(booleanSupplier);
        if (this.getData().isHardcore() && this.getDifficulty() != Difficulty.HARD) {
            this.getData().setDifficulty(Difficulty.HARD);
        }

        if (this.canSkipNight()) {
            if (this.getGameRules().getBoolean("doDaylightCycle")) {
                long l = this.data.getTimeOfDay() + 24000L;
                this.setTimeOfDay(l - l % 24000L);
            }

            this.wakeSleepingPlayers();
        }

        int i = this.calculateAmbientDarkness(1.0F);
        if (i != this.getAmbientDarkness()) {
            this.setAmbientDarkness(i);
        }

        this.tickTime();
        this.m_29372137().push("chunkSource");
        this.getChunkSource().tick(booleanSupplier);
        this.m_29372137().swap("tickPending");
        this.doScheduledTicks();
        this.m_29372137().swap("village");
        this.villages.tick();
        this.villageSiege.tick();
        this.m_29372137().swap("portalForcer");
        this.portalForcer.tick(this.getTime());
        this.m_29372137().swap("raid");
        this.f_85613996.m_65194911();
        this.m_29372137().pop();
        this.doBlockEvents();
        this.ticking = false;
    }

    public boolean isTicking() {
        return this.ticking;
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
    public void tickEntities() {
        if (this.players.isEmpty() && !this.m_04591487()) {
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
        this.m_29372137().swap("players");

        for (int i = 0; i < this.players.size(); i++) {
            Entity entity = this.players.get(i);
            Entity entity2 = entity.getMount();
            if (entity2 != null) {
                if (!entity2.removed && entity2.hasPassenger(entity)) {
                    continue;
                }

                entity.stopRiding();
            }

            this.m_29372137().push("tick");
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

            this.m_29372137().pop();
            this.m_29372137().push("remove");
            if (entity.removed) {
                int j = entity.chunkX;
                int k = entity.chunkZ;
                if (entity.inChunk && this.isChunkLoaded(j, k)) {
                    this.m_27928573(j, k).removeEntity(entity);
                }

                this.entities.remove(entity);
                this.notifyEntityRemoved(entity);
            }

            this.m_29372137().pop();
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
            this.data.setSpawnPoint(BlockPos.ORIGIN.up(this.chunkSource.getGenerator().m_91293047()));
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

            this.data.setSpawnPoint(chunkPos.getBlockPos().add(8, this.chunkSource.getGenerator().m_91293047(), 8));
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
        BonusChestFeature bonusChestFeature = Feature.f_51636534;

        for (int i = 0; i < 10; i++) {
            int j = this.data.getSpawnX() + this.random.nextInt(6) - this.random.nextInt(6);
            int k = this.data.getSpawnZ() + this.random.nextInt(6) - this.random.nextInt(6);
            BlockPos blockPos = this.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(j, 0, k)).up();
            if (bonusChestFeature.place(
                this, (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)this.chunkSource.getGenerator(), this.random, blockPos, Configuration.NONE
            )) {
                break;
            }
        }
    }

    @Nullable
    public BlockPos getForcedSpawnPoint() {
        return this.dimension.getForcedSpawnPoint();
    }

    public void save(@Nullable ProgressListener progressListener, boolean bl) throws SessionLockException {
        ServerChunkCache serverChunkCache = this.getChunkSource();
        if (!this.savingDisabled) {
            if (progressListener != null) {
                progressListener.progressStartNoAbort(new TranslatableText("menu.savingLevel"));
            }

            this.saveData();
            if (progressListener != null) {
                progressListener.progressStage(new TranslatableText("menu.savingChunks"));
            }

            serverChunkCache.m_64303010(bl);
        }
    }

    protected void saveData() throws SessionLockException {
        this.checkSessionLock();

        for (ServerWorld serverWorld : this.server.getWorlds()) {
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
        this.getDimensionDataStorage().save();
    }

    @Override
    public boolean addEntity(Entity entity) {
        return this.canAddEntity(entity) ? super.addEntity(entity) : false;
    }

    @Override
    public void loadEntities(Stream<Entity> stream) {
        stream.forEach(entity -> {
            if (this.canAddEntity(entity)) {
                this.entities.add(entity);
                this.notifyEntityAdded(entity);
            }
        });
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
        this.entitiesByNetworkId.put(entity.getNetworkId(), entity);
        this.entitiesByUuid.put(entity.getUuid(), entity);
        Entity[] entitys = entity.getParts();
        if (entitys != null) {
            for (Entity entity2 : entitys) {
                this.entitiesByNetworkId.put(entity2.getNetworkId(), entity2);
            }
        }
    }

    @Override
    protected void notifyEntityRemoved(Entity entity) {
        super.notifyEntityRemoved(entity);
        this.entitiesByNetworkId.remove(entity.getNetworkId());
        this.entitiesByUuid.remove(entity.getUuid());
        Entity[] entitys = entity.getParts();
        if (entitys != null) {
            for (Entity entity2 : entitys) {
                this.entitiesByNetworkId.remove(entity2.getNetworkId());
            }
        }
    }

    @Override
    public boolean addGlobalEntity(Entity entity) {
        if (super.addGlobalEntity(entity)) {
            this.server
                .getPlayerManager()
                .sendPacket(null, entity.x, entity.y, entity.z, 512.0, this.dimension.getType(), new AddGlobalEntityS2CPacket(entity));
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
    public Explosion explode(@Nullable Entity entity, DamageSource damageSource, double d, double e, double f, float g, boolean bl, boolean bl2) {
        Explosion explosion = new Explosion(this, entity, d, e, f, g, bl, bl2);
        if (damageSource != null) {
            explosion.setDamageSource(damageSource);
        }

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

    @Environment(EnvType.CLIENT)
    public CompletableFuture<WorldChunk> m_93951337(int i, int j, boolean bl) {
        return this.getChunkSource()
            .m_65050384(i, j, ChunkStatus.FULL_CHUNK, bl)
            .thenApply(either -> either.map(chunkAccess -> (WorldChunk)chunkAccess, c_79647026 -> null));
    }

    @Override
    public void addBlockEvent(BlockPos blockPos, Block block, int i, int j) {
        this.blockEvents.add(new BlockEvent(blockPos, block, i, j));
    }

    private void doBlockEvents() {
        while (!this.blockEvents.isEmpty()) {
            BlockEvent blockEvent = this.blockEvents.removeFirst();
            if (this.doBlockEvent(blockEvent)) {
                this.server
                    .getPlayerManager()
                    .sendPacket(
                        null,
                        blockEvent.getPos().getX(),
                        blockEvent.getPos().getY(),
                        blockEvent.getPos().getZ(),
                        64.0,
                        this.dimension.getType(),
                        new BlockEventS2CPacket(blockEvent.getPos(), blockEvent.getBlock(), blockEvent.getData(), blockEvent.getType())
                    );
            }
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
        this.chunkSource.close();
        super.close();
    }

    @Override
    protected void tickWeather() {
        boolean bl = this.isRaining();
        super.tickWeather();
        if (this.prevRain != this.rain) {
            this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(7, this.rain), this.dimension.getType());
        }

        if (this.prevThunder != this.thunder) {
            this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(8, this.thunder), this.dimension.getType());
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
    @Override
    public Entity getEntity(UUID uUID) {
        return this.entitiesByUuid.get(uUID);
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(String string, BlockPos blockPos, int i, boolean bl) {
        return this.getChunkSource().getGenerator().m_03677617(this, string, blockPos, i, bl);
    }

    @Override
    public CraftingManager getCraftingManager() {
        return this.server.getCraftingManager();
    }

    @Override
    public TagManager getTagManager() {
        return this.server.getTags();
    }

    @Override
    public void setTime(long l) {
        super.setTime(l);
        this.data.m_40744918().m_56009601(this.server, l);
    }

    @Override
    public boolean m_20316284() {
        return this.savingDisabled;
    }
}

