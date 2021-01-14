package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagContainer;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.util.CsvOutput;
import net.minecraft.util.Mth;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ReputationEventHandler;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raids;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.ForcedChunksSavedData;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerTickList;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.TickNextTickData;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.portal.PortalForcer;
import net.minecraft.world.level.saveddata.maps.MapIndex;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerLevel extends Level implements WorldGenLevel {
    public static final BlockPos END_SPAWN_POINT = new BlockPos(100, 50, 0);
    private static final Logger LOGGER = LogManager.getLogger();
    private final Int2ObjectMap<Entity> entitiesById = new Int2ObjectLinkedOpenHashMap<>();
    private final Map<UUID, Entity> entitiesByUuid = Maps.newHashMap();
    private final Queue<Entity> toAddAfterTick = Queues.newArrayDeque();
    private final List<ServerPlayer> players = Lists.newArrayList();
    private final ServerChunkCache chunkSource;
    boolean tickingEntities;
    private final MinecraftServer server;
    private final ServerLevelData serverLevelData;
    public boolean noSave;
    private boolean allPlayersSleeping;
    private int emptyTime;
    private final PortalForcer portalForcer;
    private final ServerTickList<Block> blockTicks = new ServerTickList<>(
        this, block -> block == null || block.defaultBlockState().isAir(), Registry.BLOCK::getKey, this::tickBlock
    );
    private final ServerTickList<Fluid> liquidTicks = new ServerTickList<>(
        this, fluid -> fluid == null || fluid == Fluids.EMPTY, Registry.FLUID::getKey, this::tickLiquid
    );
    private final Set<PathNavigation> navigations = Sets.newHashSet();
    protected final Raids raids;
    private final ObjectLinkedOpenHashSet<BlockEventData> blockEvents = new ObjectLinkedOpenHashSet<>();
    private boolean handlingTick;
    private final List<CustomSpawner> customSpawners;
    @Nullable
    private final EndDragonFight dragonFight;
    private final StructureFeatureManager structureFeatureManager;
    private final boolean tickTime;

    public ServerLevel(
        MinecraftServer minecraftServer,
        Executor executor,
        LevelStorageSource.LevelStorageAccess levelStorageAccess,
        ServerLevelData serverLevelData,
        ResourceKey<Level> resourceKey,
        DimensionType dimensionType,
        ChunkProgressListener chunkProgressListener,
        ChunkGenerator chunkGenerator,
        boolean bl,
        long l,
        List<CustomSpawner> list,
        boolean bl2
    ) {
        super(serverLevelData, resourceKey, dimensionType, minecraftServer::getProfiler, false, bl, l);
        this.tickTime = bl2;
        this.server = minecraftServer;
        this.customSpawners = list;
        this.serverLevelData = serverLevelData;
        this.chunkSource = new ServerChunkCache(
            this,
            levelStorageAccess,
            minecraftServer.getFixerUpper(),
            minecraftServer.getStructureManager(),
            executor,
            chunkGenerator,
            minecraftServer.getPlayerList().getViewDistance(),
            minecraftServer.forceSynchronousWrites(),
            chunkProgressListener,
            () -> minecraftServer.overworld().getDataStorage()
        );
        this.portalForcer = new PortalForcer(this);
        this.updateSkyBrightness();
        this.prepareWeather();
        this.getWorldBorder().setAbsoluteMaxSize(minecraftServer.getAbsoluteMaxWorldSize());
        this.raids = this.getDataStorage().computeIfAbsent(() -> new Raids(this), Raids.getFileId(this.dimensionType()));
        if (!minecraftServer.isSingleplayer()) {
            serverLevelData.setGameType(minecraftServer.getDefaultGameType());
        }

        this.structureFeatureManager = new StructureFeatureManager(this, minecraftServer.getWorldData().worldGenSettings());
        if (this.dimensionType().createDragonFight()) {
            this.dragonFight = new EndDragonFight(
                this, minecraftServer.getWorldData().worldGenSettings().seed(), minecraftServer.getWorldData().endDragonFightData()
            );
        } else {
            this.dragonFight = null;
        }
    }

    public void setWeatherParameters(int clearTime, int weatherTime, boolean isRaining, boolean isThundering) {
        this.serverLevelData.setClearWeatherTime(clearTime);
        this.serverLevelData.setRainTime(weatherTime);
        this.serverLevelData.setThunderTime(weatherTime);
        this.serverLevelData.setRaining(isRaining);
        this.serverLevelData.setThundering(isThundering);
    }

    @Override
    public Biome getUncachedNoiseBiome(int x, int y, int z) {
        return this.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(x, y, z);
    }

    public StructureFeatureManager structureFeatureManager() {
        return this.structureFeatureManager;
    }

    /**
     * Runs a single tick for the world
     */
    public void tick(BooleanSupplier hasTimeLeft) {
        ProfilerFiller profilerFiller = this.getProfiler();
        this.handlingTick = true;
        profilerFiller.push("world border");
        this.getWorldBorder().tick();
        profilerFiller.popPush("weather");
        boolean bl = this.isRaining();
        if (this.dimensionType().hasSkyLight()) {
            if (this.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
                int i = this.serverLevelData.getClearWeatherTime();
                int j = this.serverLevelData.getThunderTime();
                int k = this.serverLevelData.getRainTime();
                boolean bl2 = this.levelData.isThundering();
                boolean bl3 = this.levelData.isRaining();
                if (i > 0) {
                    i--;
                    j = bl2 ? 0 : 1;
                    k = bl3 ? 0 : 1;
                    bl2 = false;
                    bl3 = false;
                } else {
                    if (j > 0) {
                        if (--j == 0) {
                            bl2 = !bl2;
                        }
                    } else if (bl2) {
                        j = this.random.nextInt(12000) + 3600;
                    } else {
                        j = this.random.nextInt(168000) + 12000;
                    }

                    if (k > 0) {
                        if (--k == 0) {
                            bl3 = !bl3;
                        }
                    } else if (bl3) {
                        k = this.random.nextInt(12000) + 12000;
                    } else {
                        k = this.random.nextInt(168000) + 12000;
                    }
                }

                this.serverLevelData.setThunderTime(j);
                this.serverLevelData.setRainTime(k);
                this.serverLevelData.setClearWeatherTime(i);
                this.serverLevelData.setThundering(bl2);
                this.serverLevelData.setRaining(bl3);
            }

            this.oThunderLevel = this.thunderLevel;
            if (this.levelData.isThundering()) {
                this.thunderLevel = (float)(this.thunderLevel + 0.01);
            } else {
                this.thunderLevel = (float)(this.thunderLevel - 0.01);
            }

            this.thunderLevel = Mth.clamp(this.thunderLevel, 0.0F, 1.0F);
            this.oRainLevel = this.rainLevel;
            if (this.levelData.isRaining()) {
                this.rainLevel = (float)(this.rainLevel + 0.01);
            } else {
                this.rainLevel = (float)(this.rainLevel - 0.01);
            }

            this.rainLevel = Mth.clamp(this.rainLevel, 0.0F, 1.0F);
        }

        if (this.oRainLevel != this.rainLevel) {
            this.server
                .getPlayerList()
                .broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.rainLevel), this.dimension());
        }

        if (this.oThunderLevel != this.thunderLevel) {
            this.server
                .getPlayerList()
                .broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, this.thunderLevel), this.dimension());
        }

        if (bl != this.isRaining()) {
            if (bl) {
                this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0.0F));
            } else {
                this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0F));
            }

            this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.rainLevel));
            this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, this.thunderLevel));
        }

        if (this.allPlayersSleeping && this.players.stream().noneMatch(serverPlayer -> !serverPlayer.isSpectator() && !serverPlayer.isSleepingLongEnough())) {
            this.allPlayersSleeping = false;
            if (this.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
                long l = this.levelData.getDayTime() + 24000L;
                this.setDayTime(l - l % 24000L);
            }

            this.wakeUpAllPlayers();
            if (this.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
                this.stopWeather();
            }
        }

        this.updateSkyBrightness();
        this.tickTime();
        profilerFiller.popPush("chunkSource");
        this.getChunkSource().tick(hasTimeLeft);
        profilerFiller.popPush("tickPending");
        if (!this.isDebug()) {
            this.blockTicks.tick();
            this.liquidTicks.tick();
        }

        profilerFiller.popPush("raid");
        this.raids.tick();
        profilerFiller.popPush("blockEvents");
        this.runBlockEvents();
        this.handlingTick = false;
        profilerFiller.popPush("entities");
        boolean bl4 = !this.players.isEmpty() || !this.getForcedChunks().isEmpty();
        if (bl4) {
            this.resetEmptyTime();
        }

        if (bl4 || this.emptyTime++ < 300) {
            if (this.dragonFight != null) {
                this.dragonFight.tick();
            }

            this.tickingEntities = true;
            ObjectIterator<Entry<Entity>> objectIterator = this.entitiesById.int2ObjectEntrySet().iterator();

            while (objectIterator.hasNext()) {
                Entry<Entity> entry = objectIterator.next();
                Entity entity = entry.getValue();
                Entity entity2 = entity.getVehicle();
                if (!this.server.isSpawningAnimals() && (entity instanceof Animal || entity instanceof WaterAnimal)) {
                    entity.remove();
                }

                if (!this.server.areNpcsEnabled() && entity instanceof Npc) {
                    entity.remove();
                }

                profilerFiller.push("checkDespawn");
                if (!entity.removed) {
                    entity.checkDespawn();
                }

                profilerFiller.pop();
                if (entity2 != null) {
                    if (!entity2.removed && entity2.hasPassenger(entity)) {
                        continue;
                    }

                    entity.stopRiding();
                }

                profilerFiller.push("tick");
                if (!entity.removed && !(entity instanceof EnderDragonPart)) {
                    this.guardEntityTick(this::tickNonPassenger, entity);
                }

                profilerFiller.pop();
                profilerFiller.push("remove");
                if (entity.removed) {
                    this.removeFromChunk(entity);
                    objectIterator.remove();
                    this.onEntityRemoved(entity);
                }

                profilerFiller.pop();
            }

            this.tickingEntities = false;

            Entity entity3;
            while ((entity3 = this.toAddAfterTick.poll()) != null) {
                this.add(entity3);
            }

            this.tickBlockEntities();
        }

        profilerFiller.pop();
    }

    protected void tickTime() {
        if (this.tickTime) {
            long l = this.levelData.getGameTime() + 1L;
            this.serverLevelData.setGameTime(l);
            this.serverLevelData.getScheduledEvents().tick(this.server, l);
            if (this.levelData.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
                this.setDayTime(this.levelData.getDayTime() + 1L);
            }
        }
    }

    public void setDayTime(long time) {
        this.serverLevelData.setDayTime(time);
    }

    public void tickCustomSpawners(boolean spawnHostiles, boolean spawnPassives) {
        for (CustomSpawner customSpawner : this.customSpawners) {
            customSpawner.tick(this, spawnHostiles, spawnPassives);
        }
    }

    private void wakeUpAllPlayers() {
        this.players.stream().filter(LivingEntity::isSleeping).collect(Collectors.toList()).forEach(serverPlayer -> serverPlayer.stopSleepInBed(false, false));
    }

    public void tickChunk(LevelChunk chunk, int randomTickSpeed) {
        ChunkPos chunkPos = chunk.getPos();
        boolean bl = this.isRaining();
        int i = chunkPos.getMinBlockX();
        int j = chunkPos.getMinBlockZ();
        ProfilerFiller profilerFiller = this.getProfiler();
        profilerFiller.push("thunder");
        if (bl && this.isThundering() && this.random.nextInt(100000) == 0) {
            BlockPos blockPos = this.findLightingTargetAround(this.getBlockRandomPos(i, 0, j, 15));
            if (this.isRainingAt(blockPos)) {
                DifficultyInstance difficultyInstance = this.getCurrentDifficultyAt(blockPos);
                boolean bl2 = this.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                    && this.random.nextDouble() < difficultyInstance.getEffectiveDifficulty() * 0.01;
                if (bl2) {
                    SkeletonHorse skeletonHorse = EntityType.SKELETON_HORSE.create(this);
                    skeletonHorse.setTrap(true);
                    skeletonHorse.setAge(0);
                    skeletonHorse.setPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                    this.addFreshEntity(skeletonHorse);
                }

                LightningBolt lightningBolt = EntityType.LIGHTNING_BOLT.create(this);
                lightningBolt.moveTo(Vec3.atBottomCenterOf(blockPos));
                lightningBolt.setVisualOnly(bl2);
                this.addFreshEntity(lightningBolt);
            }
        }

        profilerFiller.popPush("iceandsnow");
        if (this.random.nextInt(16) == 0) {
            BlockPos blockPos2 = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, this.getBlockRandomPos(i, 0, j, 15));
            BlockPos blockPos3 = blockPos2.below();
            Biome biome = this.getBiome(blockPos2);
            if (biome.shouldFreeze(this, blockPos3)) {
                this.setBlockAndUpdate(blockPos3, Blocks.ICE.defaultBlockState());
            }

            if (bl && biome.shouldSnow(this, blockPos2)) {
                this.setBlockAndUpdate(blockPos2, Blocks.SNOW.defaultBlockState());
            }

            if (bl && this.getBiome(blockPos3).getPrecipitation() == Biome.Precipitation.RAIN) {
                this.getBlockState(blockPos3).getBlock().handleRain(this, blockPos3);
            }
        }

        profilerFiller.popPush("tickBlocks");
        if (randomTickSpeed > 0) {
            for (LevelChunkSection levelChunkSection : chunk.getSections()) {
                if (levelChunkSection != LevelChunk.EMPTY_SECTION && levelChunkSection.isRandomlyTicking()) {
                    int k = levelChunkSection.bottomBlockY();

                    for (int l = 0; l < randomTickSpeed; l++) {
                        BlockPos blockPos4 = this.getBlockRandomPos(i, k, j, 15);
                        profilerFiller.push("randomTick");
                        BlockState blockState = levelChunkSection.getBlockState(blockPos4.getX() - i, blockPos4.getY() - k, blockPos4.getZ() - j);
                        if (blockState.isRandomlyTicking()) {
                            blockState.randomTick(this, blockPos4, this.random);
                        }

                        FluidState fluidState = blockState.getFluidState();
                        if (fluidState.isRandomlyTicking()) {
                            fluidState.randomTick(this, blockPos4, this.random);
                        }

                        profilerFiller.pop();
                    }
                }
            }
        }

        profilerFiller.pop();
    }

    protected BlockPos findLightingTargetAround(BlockPos blockPos) {
        BlockPos blockPos2 = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos);
        AABB aABB = new AABB(blockPos2, new BlockPos(blockPos2.getX(), this.getMaxBuildHeight(), blockPos2.getZ())).inflate(3.0);
        List<LivingEntity> list = this.getEntitiesOfClass(
            LivingEntity.class, aABB, livingEntity -> livingEntity != null && livingEntity.isAlive() && this.canSeeSky(livingEntity.blockPosition())
        );
        if (!list.isEmpty()) {
            return list.get(this.random.nextInt(list.size())).blockPosition();
        }

        if (blockPos2.getY() == -1) {
            blockPos2 = blockPos2.above(2);
        }

        return blockPos2;
    }

    public boolean isHandlingTick() {
        return this.handlingTick;
    }

    /**
     * Updates the flag that indicates whether or not all players in the world are sleeping.
     */
    public void updateSleepingPlayerList() {
        this.allPlayersSleeping = false;
        if (!this.players.isEmpty()) {
            int i = 0;
            int j = 0;

            for (ServerPlayer serverPlayer : this.players) {
                if (serverPlayer.isSpectator()) {
                    i++;
                } else if (serverPlayer.isSleeping()) {
                    j++;
                }
            }

            this.allPlayersSleeping = j > 0 && j >= this.players.size() - i;
        }
    }

    public ServerScoreboard getScoreboard() {
        return this.server.getScoreboard();
    }

    /**
     * Clears the current rain and thunder weather states.
     */
    private void stopWeather() {
        this.serverLevelData.setRainTime(0);
        this.serverLevelData.setRaining(false);
        this.serverLevelData.setThunderTime(0);
        this.serverLevelData.setThundering(false);
    }

    /**
     * Resets the updateEntityTick field to 0
     */
    public void resetEmptyTime() {
        this.emptyTime = 0;
    }

    private void tickLiquid(TickNextTickData<Fluid> fluidTickEntry) {
        FluidState fluidState = this.getFluidState(fluidTickEntry.pos);
        if (fluidState.getType() == fluidTickEntry.getType()) {
            fluidState.tick(this, fluidTickEntry.pos);
        }
    }

    private void tickBlock(TickNextTickData<Block> blockTickEntry) {
        BlockState blockState = this.getBlockState(blockTickEntry.pos);
        if (blockState.is(blockTickEntry.getType())) {
            blockState.tick(this, blockTickEntry.pos, this.random);
        }
    }

    public void tickNonPassenger(Entity entity) {
        if (!(entity instanceof Player) && !this.getChunkSource().isEntityTickingChunk(entity)) {
            this.updateChunkPos(entity);
        } else {
            entity.setPosAndOldPos(entity.getX(), entity.getY(), entity.getZ());
            entity.yRotO = entity.yRot;
            entity.xRotO = entity.xRot;
            if (entity.inChunk) {
                entity.tickCount++;
                ProfilerFiller profilerFiller = this.getProfiler();
                profilerFiller.push(() -> Registry.ENTITY_TYPE.getKey(entity.getType()).toString());
                profilerFiller.incrementCounter("tickNonPassenger");
                entity.tick();
                profilerFiller.pop();
            }

            this.updateChunkPos(entity);
            if (entity.inChunk) {
                for (Entity entity2 : entity.getPassengers()) {
                    this.tickPassenger(entity, entity2);
                }
            }
        }
    }

    public void tickPassenger(Entity ridingEntity, Entity passengerEntity) {
        if (passengerEntity.removed || passengerEntity.getVehicle() != ridingEntity) {
            passengerEntity.stopRiding();
        } else if (passengerEntity instanceof Player || this.getChunkSource().isEntityTickingChunk(passengerEntity)) {
            passengerEntity.setPosAndOldPos(passengerEntity.getX(), passengerEntity.getY(), passengerEntity.getZ());
            passengerEntity.yRotO = passengerEntity.yRot;
            passengerEntity.xRotO = passengerEntity.xRot;
            if (passengerEntity.inChunk) {
                passengerEntity.tickCount++;
                ProfilerFiller profilerFiller = this.getProfiler();
                profilerFiller.push(() -> Registry.ENTITY_TYPE.getKey(passengerEntity.getType()).toString());
                profilerFiller.incrementCounter("tickPassenger");
                passengerEntity.rideTick();
                profilerFiller.pop();
            }

            this.updateChunkPos(passengerEntity);
            if (passengerEntity.inChunk) {
                for (Entity entity : passengerEntity.getPassengers()) {
                    this.tickPassenger(passengerEntity, entity);
                }
            }
        }
    }

    public void updateChunkPos(Entity entity) {
        if (entity.checkAndResetUpdateChunkPos()) {
            this.getProfiler().push("chunkCheck");
            int i = Mth.floor(entity.getX() / 16.0);
            int j = Mth.floor(entity.getY() / 16.0);
            int k = Mth.floor(entity.getZ() / 16.0);
            if (!entity.inChunk || entity.xChunk != i || entity.yChunk != j || entity.zChunk != k) {
                if (entity.inChunk && this.hasChunk(entity.xChunk, entity.zChunk)) {
                    this.getChunk(entity.xChunk, entity.zChunk).removeEntity(entity, entity.yChunk);
                }

                if (!entity.checkAndResetForcedChunkAdditionFlag() && !this.hasChunk(i, k)) {
                    if (entity.inChunk) {
                        LOGGER.warn("Entity {} left loaded chunk area", entity);
                    }

                    entity.inChunk = false;
                } else {
                    this.getChunk(i, k).addEntity(entity);
                }
            }

            this.getProfiler().pop();
        }
    }

    @Override
    public boolean mayInteract(Player player, BlockPos pos) {
        return !this.server.isUnderSpawnProtection(this, pos, player) && this.getWorldBorder().isWithinBounds(pos);
    }

    public void save(@Nullable ProgressListener progress, boolean flush, boolean skipSave) {
        ServerChunkCache serverChunkCache = this.getChunkSource();
        if (!skipSave) {
            if (progress != null) {
                progress.progressStartNoAbort(new TranslatableComponent("menu.savingLevel"));
            }

            this.saveLevelData();
            if (progress != null) {
                progress.progressStage(new TranslatableComponent("menu.savingChunks"));
            }

            serverChunkCache.save(flush);
        }
    }

    /**
     * Saves the chunks to disk.
     */
    private void saveLevelData() {
        if (this.dragonFight != null) {
            this.server.getWorldData().setEndDragonFightData(this.dragonFight.saveData());
        }

        this.getChunkSource().getDataStorage().save();
    }

    public List<Entity> getEntities(@Nullable EntityType<?> entityType, Predicate<? super Entity> predicate) {
        List<Entity> list = Lists.newArrayList();
        ServerChunkCache serverChunkCache = this.getChunkSource();

        for (Entity entity : this.entitiesById.values()) {
            if ((entityType == null || entity.getType() == entityType)
                && serverChunkCache.hasChunk(Mth.floor(entity.getX()) >> 4, Mth.floor(entity.getZ()) >> 4)
                && predicate.test(entity)) {
                list.add(entity);
            }
        }

        return list;
    }

    public List<EnderDragon> getDragons() {
        List<EnderDragon> list = Lists.newArrayList();

        for (Entity entity : this.entitiesById.values()) {
            if (entity instanceof EnderDragon && entity.isAlive()) {
                list.add((EnderDragon)entity);
            }
        }

        return list;
    }

    public List<ServerPlayer> getPlayers(Predicate<? super ServerPlayer> predicate) {
        List<ServerPlayer> list = Lists.newArrayList();

        for (ServerPlayer serverPlayer : this.players) {
            if (predicate.test(serverPlayer)) {
                list.add(serverPlayer);
            }
        }

        return list;
    }

    @Nullable
    public ServerPlayer getRandomPlayer() {
        List<ServerPlayer> list = this.getPlayers(LivingEntity::isAlive);
        return list.isEmpty() ? null : list.get(this.random.nextInt(list.size()));
    }

    @Override
    public boolean addFreshEntity(Entity entity) {
        return this.addEntity(entity);
    }

    /**
     * Used for "unnatural" ways of entities appearing in the world, e.g. summon command, interdimensional teleports
     */
    public boolean addWithUUID(Entity entity) {
        return this.addEntity(entity);
    }

    public void addFromAnotherDimension(Entity entity) {
        boolean bl = entity.forcedLoading;
        entity.forcedLoading = true;
        this.addWithUUID(entity);
        entity.forcedLoading = bl;
        this.updateChunkPos(entity);
    }

    public void addDuringCommandTeleport(ServerPlayer player) {
        this.addPlayer(player);
        this.updateChunkPos(player);
    }

    public void addDuringPortalTeleport(ServerPlayer player) {
        this.addPlayer(player);
        this.updateChunkPos(player);
    }

    public void addNewPlayer(ServerPlayer player) {
        this.addPlayer(player);
    }

    public void addRespawnedPlayer(ServerPlayer player) {
        this.addPlayer(player);
    }

    private void addPlayer(ServerPlayer player) {
        Entity entity = this.entitiesByUuid.get(player.getUUID());
        if (entity != null) {
            LOGGER.warn("Force-added player with duplicate UUID {}", player.getUUID().toString());
            entity.unRide();
            this.removePlayerImmediately((ServerPlayer)entity);
        }

        this.players.add(player);
        this.updateSleepingPlayerList();
        ChunkAccess chunkAccess = this.getChunk(Mth.floor(player.getX() / 16.0), Mth.floor(player.getZ() / 16.0), ChunkStatus.FULL, true);
        if (chunkAccess instanceof LevelChunk) {
            chunkAccess.addEntity(player);
        }

        this.add(player);
    }

    /**
     * Called when an entity is spawned in the world. This includes players.
     */
    private boolean addEntity(Entity entity) {
        if (entity.removed) {
            LOGGER.warn("Tried to add entity {} but it was marked as removed already", EntityType.getKey(entity.getType()));
            return false;
        }

        if (this.isUUIDUsed(entity)) {
            return false;
        }

        ChunkAccess chunkAccess = this.getChunk(Mth.floor(entity.getX() / 16.0), Mth.floor(entity.getZ() / 16.0), ChunkStatus.FULL, entity.forcedLoading);
        if (!(chunkAccess instanceof LevelChunk)) {
            return false;
        }

        chunkAccess.addEntity(entity);
        this.add(entity);
        return true;
    }

    public boolean loadFromChunk(Entity entity) {
        if (this.isUUIDUsed(entity)) {
            return false;
        }

        this.add(entity);
        return true;
    }

    private boolean isUUIDUsed(Entity entity) {
        UUID uUID = entity.getUUID();
        Entity entity2 = this.findAddedOrPendingEntity(uUID);
        if (entity2 == null) {
            return false;
        }

        LOGGER.warn(
            "Trying to add entity with duplicated UUID {}. Existing {}#{}, new: {}#{}",
            uUID,
            EntityType.getKey(entity2.getType()),
            entity2.getId(),
            EntityType.getKey(entity.getType()),
            entity.getId()
        );
        return true;
    }

    @Nullable
    private Entity findAddedOrPendingEntity(UUID uUID) {
        Entity entity = this.entitiesByUuid.get(uUID);
        if (entity != null) {
            return entity;
        }

        if (this.tickingEntities) {
            for (Entity entity2 : this.toAddAfterTick) {
                if (entity2.getUUID().equals(uUID)) {
                    return entity2;
                }
            }
        }

        return null;
    }

    /**
     * Attempts to summon an entity and it's passangers. They will only be summoned if all entities are unique and not already in queue to be summoned.
     */
    public boolean tryAddFreshEntityWithPassengers(Entity entity) {
        if (entity.getSelfAndPassengers().anyMatch(this::isUUIDUsed)) {
            return false;
        }

        this.addFreshEntityWithPassengers(entity);
        return true;
    }

    public void unload(LevelChunk chunk) {
        this.blockEntitiesToUnload.addAll(chunk.getBlockEntities().values());
        ClassInstanceMultiMap[] var2 = chunk.getEntitySections();
        int var3 = var2.length;

        for (int var4 = 0; var4 < var3; var4++) {
            for (Entity entity : var2[var4]) {
                if (!(entity instanceof ServerPlayer)) {
                    if (this.tickingEntities) {
                        throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("Removing entity while ticking!"));
                    }

                    this.entitiesById.remove(entity.getId());
                    this.onEntityRemoved(entity);
                }
            }
        }
    }

    public void onEntityRemoved(Entity entity) {
        if (entity instanceof EnderDragon) {
            for (EnderDragonPart enderDragonPart : ((EnderDragon)entity).getSubEntities()) {
                enderDragonPart.remove();
            }
        }

        this.entitiesByUuid.remove(entity.getUUID());
        this.getChunkSource().removeEntity(entity);
        if (entity instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)entity;
            this.players.remove(serverPlayer);
        }

        this.getScoreboard().entityRemoved(entity);
        if (entity instanceof Mob) {
            this.navigations.remove(((Mob)entity).getNavigation());
        }
    }

    private void add(Entity entity) {
        if (this.tickingEntities) {
            this.toAddAfterTick.add(entity);
        } else {
            this.entitiesById.put(entity.getId(), entity);
            if (entity instanceof EnderDragon) {
                for (EnderDragonPart enderDragonPart : ((EnderDragon)entity).getSubEntities()) {
                    this.entitiesById.put(enderDragonPart.getId(), enderDragonPart);
                }
            }

            this.entitiesByUuid.put(entity.getUUID(), entity);
            this.getChunkSource().addEntity(entity);
            if (entity instanceof Mob) {
                this.navigations.add(((Mob)entity).getNavigation());
            }
        }
    }

    public void despawn(Entity entity) {
        if (this.tickingEntities) {
            throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("Removing entity while ticking!"));
        }

        this.removeFromChunk(entity);
        this.entitiesById.remove(entity.getId());
        this.onEntityRemoved(entity);
    }

    private void removeFromChunk(Entity entity) {
        ChunkAccess chunkAccess = this.getChunk(entity.xChunk, entity.zChunk, ChunkStatus.FULL, false);
        if (chunkAccess instanceof LevelChunk) {
            ((LevelChunk)chunkAccess).removeEntity(entity);
        }
    }

    public void removePlayerImmediately(ServerPlayer serverPlayer) {
        serverPlayer.remove();
        this.despawn(serverPlayer);
        this.updateSleepingPlayerList();
    }

    @Override
    public void destroyBlockProgress(int breakerId, BlockPos pos, int progress) {
        for (ServerPlayer serverPlayer : this.server.getPlayerList().getPlayers()) {
            if (serverPlayer != null && serverPlayer.level == this && serverPlayer.getId() != breakerId) {
                double d = pos.getX() - serverPlayer.getX();
                double e = pos.getY() - serverPlayer.getY();
                double f = pos.getZ() - serverPlayer.getZ();
                if (d * d + e * e + f * f < 1024.0) {
                    serverPlayer.connection.send(new ClientboundBlockDestructionPacket(breakerId, pos, progress));
                }
            }
        }
    }

    @Override
    public void playSound(@Nullable Player player, double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch) {
        this.server
            .getPlayerList()
            .broadcast(
                player, x, y, z, volume > 1.0F ? 16.0F * volume : 16.0, this.dimension(), new ClientboundSoundPacket(sound, category, x, y, z, volume, pitch)
            );
    }

    @Override
    public void playSound(@Nullable Player player, Entity entity, SoundEvent event, SoundSource category, float volume, float pitch) {
        this.server
            .getPlayerList()
            .broadcast(
                player,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                volume > 1.0F ? 16.0F * volume : 16.0,
                this.dimension(),
                new ClientboundSoundEntityPacket(event, category, entity, volume, pitch)
            );
    }

    @Override
    public void globalLevelEvent(int id, BlockPos pos, int data) {
        this.server.getPlayerList().broadcastAll(new ClientboundLevelEventPacket(id, pos, data, true));
    }

    @Override
    public void levelEvent(@Nullable Player player, int type, BlockPos pos, int data) {
        this.server
            .getPlayerList()
            .broadcast(player, pos.getX(), pos.getY(), pos.getZ(), 64.0, this.dimension(), new ClientboundLevelEventPacket(type, pos, data, false));
    }

    /**
     * Flags are as in setBlockState
     */
    @Override
    public void sendBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags) {
        this.getChunkSource().blockChanged(pos);
        VoxelShape voxelShape = oldState.getCollisionShape(this, pos);
        VoxelShape voxelShape2 = newState.getCollisionShape(this, pos);
        if (Shapes.joinIsNotEmpty(voxelShape, voxelShape2, BooleanOp.NOT_SAME)) {
            for (PathNavigation pathNavigation : this.navigations) {
                if (!pathNavigation.hasDelayedRecomputation()) {
                    pathNavigation.recomputePath(pos);
                }
            }
        }
    }

    /**
     * sends a Packet 38 (Entity Status) to all tracked players of that entity
     */
    @Override
    public void broadcastEntityEvent(Entity entity, byte state) {
        this.getChunkSource().broadcastAndSend(entity, new ClientboundEntityEventPacket(entity, state));
    }

    /**
     * Gets the world's chunk provider
     */
    public ServerChunkCache getChunkSource() {
        return this.chunkSource;
    }

    @Override
    public Explosion explode(
        @Nullable Entity exploder,
        @Nullable DamageSource damageSource,
        @Nullable ExplosionDamageCalculator context,
        double x,
        double y,
        double z,
        float size,
        boolean causesFire,
        Explosion.BlockInteraction mode
    ) {
        Explosion explosion = new Explosion(this, exploder, damageSource, context, x, y, z, size, causesFire, mode);
        explosion.explode();
        explosion.finalizeExplosion(false);
        if (mode == Explosion.BlockInteraction.NONE) {
            explosion.clearToBlow();
        }

        for (ServerPlayer serverPlayer : this.players) {
            if (serverPlayer.distanceToSqr(x, y, z) < 4096.0) {
                serverPlayer.connection.send(new ClientboundExplodePacket(x, y, z, size, explosion.getToBlow(), explosion.getHitPlayers().get(serverPlayer)));
            }
        }

        return explosion;
    }

    @Override
    public void blockEvent(BlockPos pos, Block block, int eventID, int eventParam) {
        this.blockEvents.add(new BlockEventData(pos, block, eventID, eventParam));
    }

    private void runBlockEvents() {
        while (!this.blockEvents.isEmpty()) {
            BlockEventData blockEventData = this.blockEvents.removeFirst();
            if (this.doBlockEvent(blockEventData)) {
                this.server
                    .getPlayerList()
                    .broadcast(
                        null,
                        blockEventData.getPos().getX(),
                        blockEventData.getPos().getY(),
                        blockEventData.getPos().getZ(),
                        64.0,
                        this.dimension(),
                        new ClientboundBlockEventPacket(
                            blockEventData.getPos(), blockEventData.getBlock(), blockEventData.getParamA(), blockEventData.getParamB()
                        )
                    );
            }
        }
    }

    private boolean doBlockEvent(BlockEventData event) {
        BlockState blockState = this.getBlockState(event.getPos());
        return blockState.is(event.getBlock()) ? blockState.triggerEvent(this, event.getPos(), event.getParamA(), event.getParamB()) : false;
    }

    public ServerTickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    public ServerTickList<Fluid> getLiquidTicks() {
        return this.liquidTicks;
    }

    @Nonnull
    @Override
    public MinecraftServer getServer() {
        return this.server;
    }

    public PortalForcer getPortalForcer() {
        return this.portalForcer;
    }

    public StructureManager getStructureManager() {
        return this.server.getStructureManager();
    }

    public <T extends ParticleOptions> int sendParticles(
        T type, double posX, double posY, double posZ, int particleCount, double xOffset, double yOffset, double zOffset, double speed
    ) {
        ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = new ClientboundLevelParticlesPacket(
            type, false, posX, posY, posZ, (float)xOffset, (float)yOffset, (float)zOffset, (float)speed, particleCount
        );
        int i = 0;

        for (int j = 0; j < this.players.size(); j++) {
            ServerPlayer serverPlayer = this.players.get(j);
            if (this.sendParticles(serverPlayer, false, posX, posY, posZ, clientboundLevelParticlesPacket)) {
                i++;
            }
        }

        return i;
    }

    public <T extends ParticleOptions> boolean sendParticles(
        ServerPlayer player,
        T type,
        boolean longDistance,
        double posX,
        double posY,
        double posZ,
        int particleCount,
        double xOffset,
        double yOffset,
        double zOffset,
        double speed
    ) {
        Packet<?> packet = new ClientboundLevelParticlesPacket(
            type, longDistance, posX, posY, posZ, (float)xOffset, (float)yOffset, (float)zOffset, (float)speed, particleCount
        );
        return this.sendParticles(player, longDistance, posX, posY, posZ, packet);
    }

    private boolean sendParticles(ServerPlayer player, boolean longDistance, double posX, double posY, double posZ, Packet<?> packet) {
        if (player.getLevel() != this) {
            return false;
        } else {
            BlockPos blockPos = player.blockPosition();
            if (blockPos.closerThan(new Vec3(posX, posY, posZ), longDistance ? 512.0 : 32.0)) {
                player.connection.send(packet);
                return true;
            } else {
                return false;
            }
        }
    }

    /**
     * Returns the Entity with the given ID, or null if it doesn't exist in this World.
     */
    @Nullable
    @Override
    public Entity getEntity(int id) {
        return this.entitiesById.get(id);
    }

    @Nullable
    public Entity getEntity(UUID uniqueId) {
        return this.entitiesByUuid.get(uniqueId);
    }

    @Nullable
    public BlockPos findNearestMapFeature(StructureFeature<?> structure, BlockPos pos, int radius, boolean skipExistingChunks) {
        return !this.server.getWorldData().worldGenSettings().generateFeatures()
            ? null
            : this.getChunkSource().getGenerator().findNearestMapFeature(this, structure, pos, radius, skipExistingChunks);
    }

    @Nullable
    public BlockPos findNearestBiome(Biome biome, BlockPos pos, int radius, int increment) {
        return this.getChunkSource()
            .getGenerator()
            .getBiomeSource()
            .findBiomeHorizontal(pos.getX(), pos.getY(), pos.getZ(), radius, increment, biome2 -> biome2 == biome, this.random, true);
    }

    @Override
    public RecipeManager getRecipeManager() {
        return this.server.getRecipeManager();
    }

    @Override
    public TagContainer getTagManager() {
        return this.server.getTags();
    }

    @Override
    public boolean noSave() {
        return this.noSave;
    }

    @Override
    public RegistryAccess registryAccess() {
        return this.server.registryAccess();
    }

    public DimensionDataStorage getDataStorage() {
        return this.getChunkSource().getDataStorage();
    }

    @Nullable
    @Override
    public MapItemSavedData getMapData(String mapName) {
        return this.getServer().overworld().getDataStorage().get(() -> new MapItemSavedData(mapName), mapName);
    }

    @Override
    public void setMapData(MapItemSavedData mapItemSavedData) {
        this.getServer().overworld().getDataStorage().set(mapItemSavedData);
    }

    @Override
    public int getFreeMapId() {
        return this.getServer().overworld().getDataStorage().computeIfAbsent(MapIndex::new, "idcounts").getFreeAuxValueForMap();
    }

    public void setDefaultSpawnPos(BlockPos pos, float angle) {
        ChunkPos chunkPos = new ChunkPos(new BlockPos(this.levelData.getXSpawn(), 0, this.levelData.getZSpawn()));
        this.levelData.setSpawn(pos, angle);
        this.getChunkSource().removeRegionTicket(TicketType.START, chunkPos, 11, Unit.INSTANCE);
        this.getChunkSource().addRegionTicket(TicketType.START, new ChunkPos(pos), 11, Unit.INSTANCE);
        this.getServer().getPlayerList().broadcastAll(new ClientboundSetDefaultSpawnPositionPacket(pos, angle));
    }

    public BlockPos getSharedSpawnPos() {
        BlockPos blockPos = new BlockPos(this.levelData.getXSpawn(), this.levelData.getYSpawn(), this.levelData.getZSpawn());
        if (!this.getWorldBorder().isWithinBounds(blockPos)) {
            blockPos = this.getHeightmapPos(
                Heightmap.Types.MOTION_BLOCKING, new BlockPos(this.getWorldBorder().getCenterX(), 0.0, this.getWorldBorder().getCenterZ())
            );
        }

        return blockPos;
    }

    public float getSharedSpawnAngle() {
        return this.levelData.getSpawnAngle();
    }

    public LongSet getForcedChunks() {
        ForcedChunksSavedData forcedChunksSavedData = this.getDataStorage().get(ForcedChunksSavedData::new, "chunks");
        return forcedChunksSavedData != null ? LongSets.unmodifiable(forcedChunksSavedData.getChunks()) : LongSets.EMPTY_SET;
    }

    public boolean setChunkForced(int chunkX, int chunkZ, boolean add) {
        ForcedChunksSavedData forcedChunksSavedData = this.getDataStorage().computeIfAbsent(ForcedChunksSavedData::new, "chunks");
        ChunkPos chunkPos = new ChunkPos(chunkX, chunkZ);
        long l = chunkPos.toLong();
        boolean bl;
        if (add) {
            bl = forcedChunksSavedData.getChunks().add(l);
            if (bl) {
                this.getChunk(chunkX, chunkZ);
            }
        } else {
            bl = forcedChunksSavedData.getChunks().remove(l);
        }

        forcedChunksSavedData.setDirty(bl);
        if (bl) {
            this.getChunkSource().updateChunkForced(chunkPos, add);
        }

        return bl;
    }

    @Override
    public List<ServerPlayer> players() {
        return this.players;
    }

    @Override
    public void onBlockStateChange(BlockPos pos, BlockState blockState, BlockState newState) {
        Optional<PoiType> optional = PoiType.forState(blockState);
        Optional<PoiType> optional2 = PoiType.forState(newState);
        if (!Objects.equals(optional, optional2)) {
            BlockPos blockPos = pos.immutable();
            optional.ifPresent(poiType -> this.getServer().execute(() -> {
                this.getPoiManager().remove(blockPos);
                DebugPackets.sendPoiRemovedPacket(this, blockPos);
            }));
            optional2.ifPresent(poiType -> this.getServer().execute(() -> {
                this.getPoiManager().add(blockPos, poiType);
                DebugPackets.sendPoiAddedPacket(this, blockPos);
            }));
        }
    }

    public PoiManager getPoiManager() {
        return this.getChunkSource().getPoiManager();
    }

    public boolean isVillage(BlockPos pos) {
        return this.isCloseToVillage(pos, 1);
    }

    public boolean isVillage(SectionPos pos) {
        return this.isVillage(pos.center());
    }

    public boolean isCloseToVillage(BlockPos pos, int sections) {
        return sections > 6 ? false : this.sectionsToVillage(SectionPos.of(pos)) <= sections;
    }

    public int sectionsToVillage(SectionPos pos) {
        return this.getPoiManager().sectionsToVillage(pos);
    }

    public Raids getRaids() {
        return this.raids;
    }

    @Nullable
    public Raid getRaidAt(BlockPos pos) {
        return this.raids.getNearbyRaid(pos, 9216);
    }

    public boolean isRaided(BlockPos pos) {
        return this.getRaidAt(pos) != null;
    }

    public void onReputationEvent(ReputationEventType type, Entity target, ReputationEventHandler host) {
        host.onReputationEventFrom(type, target);
    }

    public void saveDebugReport(Path path) throws IOException {
        ChunkMap chunkMap = this.getChunkSource().chunkMap;

        try (Writer writer = Files.newBufferedWriter(path.resolve("stats.txt"))) {
            writer.write(String.format("spawning_chunks: %d\n", chunkMap.getDistanceManager().getNaturalSpawnChunkCount()));
            NaturalSpawner.SpawnState spawnState = this.getChunkSource().getLastSpawnState();
            if (spawnState != null) {
                for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<MobCategory> entry : spawnState.getMobCategoryCounts().object2IntEntrySet()) {
                    writer.write(String.format("spawn_count.%s: %d\n", entry.getKey().getName(), entry.getIntValue()));
                }
            }

            writer.write(String.format("entities: %d\n", this.entitiesById.size()));
            writer.write(String.format("block_entities: %d\n", this.blockEntityList.size()));
            writer.write(String.format("block_ticks: %d\n", this.getBlockTicks().size()));
            writer.write(String.format("fluid_ticks: %d\n", this.getLiquidTicks().size()));
            writer.write("distance_manager: " + chunkMap.getDistanceManager().getDebugStatus() + "\n");
            writer.write(String.format("pending_tasks: %d\n", this.getChunkSource().getPendingTasksCount()));
        }

        CrashReport crashReport = new CrashReport("Level dump", new Exception("dummy"));
        this.fillReportDetails(crashReport);

        try (Writer writer2 = Files.newBufferedWriter(path.resolve("example_crash.txt"))) {
            writer2.write(crashReport.getFriendlyReport());
        }

        Path path2 = path.resolve("chunks.csv");

        try (Writer writer3 = Files.newBufferedWriter(path2)) {
            chunkMap.dumpChunks(writer3);
        }

        Path path3 = path.resolve("entities.csv");

        try (Writer writer4 = Files.newBufferedWriter(path3)) {
            dumpEntities(writer4, this.entitiesById.values());
        }

        Path path4 = path.resolve("block_entities.csv");

        try (Writer writer5 = Files.newBufferedWriter(path4)) {
            this.dumpBlockEntities(writer5);
        }
    }

    private static void dumpEntities(Writer writer, Iterable<Entity> entities) throws IOException {
        CsvOutput csvOutput = CsvOutput.builder()
            .addColumn("x")
            .addColumn("y")
            .addColumn("z")
            .addColumn("uuid")
            .addColumn("type")
            .addColumn("alive")
            .addColumn("display_name")
            .addColumn("custom_name")
            .build(writer);

        for (Entity entity : entities) {
            Component component = entity.getCustomName();
            Component component2 = entity.getDisplayName();
            csvOutput.writeRow(
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                entity.getUUID(),
                Registry.ENTITY_TYPE.getKey(entity.getType()),
                entity.isAlive(),
                component2.getString(),
                component != null ? component.getString() : null
            );
        }
    }

    private void dumpBlockEntities(Writer writer) throws IOException {
        CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("y").addColumn("z").addColumn("type").build(writer);

        for (BlockEntity blockEntity : this.blockEntityList) {
            BlockPos blockPos = blockEntity.getBlockPos();
            csvOutput.writeRow(blockPos.getX(), blockPos.getY(), blockPos.getZ(), Registry.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType()));
        }
    }

    @VisibleForTesting
    public void clearBlockEvents(BoundingBox boundingBox) {
        this.blockEvents.removeIf(blockEventData -> boundingBox.isInside(blockEventData.getPos()));
    }

    @Override
    public void blockUpdated(BlockPos pos, Block block) {
        if (!this.isDebug()) {
            this.updateNeighborsAt(pos, block);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getShade(Direction direction, boolean isShade) {
        return 1.0F;
    }

    /**
     * Gets an unmodifiable iterator of all loaded entities in the world.
     */
    public Iterable<Entity> getAllEntities() {
        return Iterables.unmodifiableIterable(this.entitiesById.values());
    }

    @Override
    public String toString() {
        return "ServerLevel[" + this.serverLevelData.getLevelName() + "]";
    }

    public boolean isFlat() {
        return this.server.getWorldData().worldGenSettings().isFlatWorld();
    }

    /**
     * gets the random world seed
     */
    @Override
    public long getSeed() {
        return this.server.getWorldData().worldGenSettings().seed();
    }

    @Nullable
    public EndDragonFight dragonFight() {
        return this.dragonFight;
    }

    @Override
    public Stream<? extends StructureStart<?>> startsForFeature(SectionPos pos, StructureFeature<?> structure) {
        return this.structureFeatureManager().startsForFeature(pos, structure);
    }

    @Override
    public ServerLevel getLevel() {
        return this;
    }

    @VisibleForTesting
    public String getWatchdogStats() {
        return String.format(
            "players: %s, entities: %d [%s], block_entities: %d [%s], block_ticks: %d, fluid_ticks: %d, chunk_source: %s",
            this.players.size(),
            this.entitiesById.size(),
            getTypeCount(this.entitiesById.values(), entity -> Registry.ENTITY_TYPE.getKey(entity.getType())),
            this.tickableBlockEntities.size(),
            getTypeCount(this.tickableBlockEntities, blockEntity -> Registry.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType())),
            this.getBlockTicks().size(),
            this.getLiquidTicks().size(),
            this.gatherChunkSourceStats()
        );
    }

    private static <T> String getTypeCount(Collection<T> collection, Function<T, ResourceLocation> function) {
        try {
            Object2IntOpenHashMap<ResourceLocation> object2IntOpenHashMap = new Object2IntOpenHashMap<>();

            for (T object : collection) {
                ResourceLocation resourceLocation = function.apply(object);
                object2IntOpenHashMap.addTo(resourceLocation, 1);
            }

            return object2IntOpenHashMap.object2IntEntrySet()
                .stream()
                .sorted(Comparator.comparing(it.unimi.dsi.fastutil.objects.Object2IntMap.Entry::getIntValue).reversed())
                .limit(5L)
                .map(entry -> entry.getKey() + ":" + entry.getIntValue())
                .collect(Collectors.joining(","));
        } catch (Exception exception) {
            return "";
        }
    }

    public static void makeObsidianPlatform(ServerLevel serverLevel) {
        BlockPos blockPos = END_SPAWN_POINT;
        int i = blockPos.getX();
        int j = blockPos.getY() - 2;
        int k = blockPos.getZ();
        BlockPos.betweenClosed(i - 2, j + 1, k - 2, i + 2, j + 3, k + 2)
            .forEach(blockPosx -> serverLevel.setBlockAndUpdate(blockPosx, Blocks.AIR.defaultBlockState()));
        BlockPos.betweenClosed(i - 2, j, k - 2, i + 2, j, k + 2)
            .forEach(blockPosx -> serverLevel.setBlockAndUpdate(blockPosx, Blocks.OBSIDIAN.defaultBlockState()));
    }
}

