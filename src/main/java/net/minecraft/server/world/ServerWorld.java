package net.minecraft.server.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonPart;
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
import net.minecraft.network.packet.s2c.play.BlockMiningProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.server.EntityMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.scoreboard.ServerScoreboard;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.server.world.tick.ScheduledTick;
import net.minecraft.server.world.tick.ServerTickList;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.TagManager;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_06180052;
import net.minecraft.unmapped.C_21270082;
import net.minecraft.unmapped.C_27121018;
import net.minecraft.unmapped.C_58202347;
import net.minecraft.unmapped.C_61669465;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_75765617;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.Tickable;
import net.minecraft.util.TypeInstanceMultiMap;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.SavedForcedChunkData;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.BonusChestFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.storage.AlphaWorldStorage;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import net.minecraft.world.village.SavedVillageData;
import net.minecraft.world.village.VillageSiege;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerWorld extends World {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<Entity> f_05126744 = Lists.newArrayList();
    private final List<Entity> f_43626178 = Lists.newArrayList();
    private final Int2ObjectHashMap<Entity> f_56247673 = new Int2ObjectHashMap<>();
    private final List<Entity> f_24483513 = Lists.newArrayList();
    private final List<BlockEntity> f_65056429 = Lists.newArrayList();
    private final MinecraftServer server;
    private final AlphaWorldStorage f_63102719;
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
    private final List<PathNavigation> f_30018814 = Lists.newArrayList();
    protected final VillageSiege villageSiege = new VillageSiege(this);
    private final ObjectLinkedOpenHashSet<BlockEvent> blockEvents = new ObjectLinkedOpenHashSet<>();
    private boolean ticking;

    public ServerWorld(
        MinecraftServer minecraftServer,
        Executor executor,
        AlphaWorldStorage alphaWorldStorage,
        WorldData worldData,
        DimensionType dimensionType,
        C_74621486 c_74621486,
        C_27121018 c_27121018
    ) {
        super(
            worldData,
            dimensionType,
            (world, dimension) -> new ServerChunkCache(
                (ServerWorld)world,
                alphaWorldStorage.m_52081685(),
                alphaWorldStorage.m_09353902(),
                alphaWorldStorage.m_86365275(),
                executor,
                dimension.createChunkGenerator(),
                minecraftServer.getPlayerManager().getChunkViewDistance(),
                c_27121018,
                () -> minecraftServer.getWorld(DimensionType.OVERWORLD).m_56962503()
            ),
            c_74621486,
            false
        );
        this.f_63102719 = alphaWorldStorage;
        this.server = minecraftServer;
        this.entityMap = new EntityMap(this);
        this.portalForcer = new PortalForcer(this);
        this.initAmbientDarkness();
        this.initWeather();
        this.getWorldBorder().setMaxSize(minecraftServer.getMaxWorldSize());
        this.f_85613996 = this.m_56962503().m_34885892(() -> new C_21270082(this), C_21270082.m_77643061(this.dimension));
        SavedDataStorage savedDataStorage = (this.dimension.getType() == DimensionType.OVERWORLD ? this : this.getServer().getWorld(DimensionType.OVERWORLD))
            .m_56962503();
        this.villages = savedDataStorage.m_34885892(() -> new SavedVillageData(this), SavedVillageData.getId(this.dimension));
        this.villages.m_39980271();
        if (!minecraftServer.isSingleplayer()) {
            this.getData().setDefaultGameMode(minecraftServer.getDefaultGameMode());
        }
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

    public void m_16299344(WorldChunk worldChunk, int i) {
        ChunkPos chunkPos = worldChunk.getPos();
        boolean bl = this.isRaining();
        int j = chunkPos.getMinBlockPosX();
        int k = chunkPos.getMinBlockPosZ();
        C_74621486 c_74621486 = this.m_29372137();
        c_74621486.push("thunder");
        if (bl && this.isThundering() && this.random.nextInt(100000) == 0) {
            BlockPos blockPos = this.m_94028793(this.m_55996492(j, 0, k, 15));
            if (this.isRaining(blockPos)) {
                LocalDifficulty localDifficulty = this.getLocalDifficulty(blockPos);
                boolean bl2 = this.getGameRules().getBoolean("doMobSpawning") && this.random.nextDouble() < localDifficulty.get() * 0.01;
                if (bl2) {
                    SkeletonHorseEntity skeletonHorseEntity = new SkeletonHorseEntity(this);
                    skeletonHorseEntity.setIsTrap(true);
                    skeletonHorseEntity.setBreedingAge(0);
                    skeletonHorseEntity.setPosition(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                    this.addEntity(skeletonHorseEntity);
                }

                this.m_06673757(new LightningBoltEntity(this, blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, bl2));
            }
        }

        c_74621486.swap("iceandsnow");
        if (this.random.nextInt(16) == 0) {
            BlockPos blockPos2 = this.getHeight(HeightMap.Type.MOTION_BLOCKING, this.m_55996492(j, 0, k, 15));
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

        c_74621486.swap("tickBlocks");
        if (i > 0) {
            for (WorldChunkSection worldChunkSection : worldChunk.getSections()) {
                if (worldChunkSection != WorldChunk.EMPTY && worldChunkSection.isRandomlyTicking()) {
                    int l = worldChunkSection.getOffsetY();

                    for (int m = 0; m < i; m++) {
                        BlockPos blockPos4 = this.m_55996492(j, l, k, 15);
                        c_74621486.push("randomTick");
                        BlockState blockState = worldChunkSection.getBlockState(blockPos4.getX() - j, blockPos4.getY() - l, blockPos4.getZ() - k);
                        if (blockState.ticksRandomly()) {
                            blockState.randomTick(this, blockPos4, this.random);
                        }

                        FluidState fluidState = worldChunkSection.getFluidState(blockPos4.getX() - j, blockPos4.getY() - l, blockPos4.getZ() - k);
                        if (fluidState.ticksRandomly()) {
                            fluidState.randomTick(this, blockPos4, this.random);
                        }

                        c_74621486.pop();
                    }
                }
            }
        }

        c_74621486.pop();
    }

    protected BlockPos m_94028793(BlockPos blockPos) {
        BlockPos blockPos2 = this.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos);
        Box box = new Box(blockPos2, new BlockPos(blockPos2.getX(), this.getHeight(), blockPos2.getZ())).expand(3.0);
        List<LivingEntity> list = this.getEntities(
            LivingEntity.class, box, livingEntity -> livingEntity != null && livingEntity.isAlive() && this.hasSkyAccess(livingEntity.getSourceBlockPos())
        );
        if (!list.isEmpty()) {
            return list.get(this.random.nextInt(list.size())).getSourceBlockPos();
        }

        if (blockPos2.getY() == -1) {
            blockPos2 = blockPos2.up(2);
        }

        return blockPos2;
    }

    public boolean isTicking() {
        return this.ticking;
    }

    public void m_82212843() {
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

    public void m_57128635() {
        if (this.players.isEmpty() && this.m_52868788().isEmpty()) {
            if (this.idleTimeout++ >= 300) {
                return;
            }
        } else {
            this.resetIdleTimeout();
        }

        this.dimension.tick();
        C_74621486 c_74621486 = this.m_29372137();
        c_74621486.push("entities");
        c_74621486.push("global");

        for (int i = 0; i < this.f_05126744.size(); i++) {
            Entity entity = this.f_05126744.get(i);

            try {
                entity.ticks++;
                entity.tick();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Ticking entity");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being ticked");
                if (entity == null) {
                    crashReportCategory.add("Entity", "~~NULL~~");
                } else {
                    entity.populateCrashReport(crashReportCategory);
                }

                throw new CrashException(crashReport);
            }

            if (entity.removed) {
                this.f_05126744.remove(i--);
            }
        }

        c_74621486.swap("remove");
        this.m_85130122();
        this.m_67258504();
        c_74621486.swap("regular");

        for (int j = 0; j < this.f_43626178.size(); j++) {
            Entity entity2 = this.f_43626178.get(j);
            Entity entity3 = entity2.getMount();
            if (entity3 != null) {
                if (!entity3.removed && entity3.hasPassenger(entity2)) {
                    continue;
                }

                entity2.stopRiding();
            }

            c_74621486.push("tick");
            if (!entity2.removed && !(entity2 instanceof ServerPlayerEntity)) {
                try {
                    this.tickEntity(entity2);
                } catch (Throwable throwable2) {
                    CrashReport crashReport2 = CrashReport.of(throwable2, "Ticking entity");
                    CrashReportCategory crashReportCategory2 = crashReport2.addCategory("Entity being ticked");
                    entity2.populateCrashReport(crashReportCategory2);
                    throw new CrashException(crashReport2);
                }
            }

            c_74621486.pop();
            c_74621486.push("remove");
            if (this.m_34769605(entity2)) {
                j--;
            }

            c_74621486.pop();
        }

        c_74621486.swap("blockEntities");
        if (!this.f_65056429.isEmpty()) {
            this.tickingBlockEntities.removeAll(this.f_65056429);
            this.blockEntities.removeAll(this.f_65056429);
            this.f_65056429.clear();
        }

        this.isTickingBlockEntities = true;
        Iterator<BlockEntity> iterator = this.tickingBlockEntities.iterator();

        while (iterator.hasNext()) {
            BlockEntity blockEntity = iterator.next();
            if (!blockEntity.isRemoved() && blockEntity.hasWorld()) {
                BlockPos blockPos = blockEntity.getPos();
                if (this.isChunkLoaded(blockPos) && this.getWorldBorder().contains(blockPos)) {
                    try {
                        c_74621486.push(() -> String.valueOf(BlockEntityType.getKey(blockEntity.getType())));
                        ((Tickable)blockEntity).tick();
                        c_74621486.pop();
                    } catch (Throwable throwable3) {
                        CrashReport crashReport3 = CrashReport.of(throwable3, "Ticking block entity");
                        CrashReportCategory crashReportCategory3 = crashReport3.addCategory("Block entity being ticked");
                        blockEntity.populateCrashReport(crashReportCategory3);
                        throw new CrashException(crashReport3);
                    }
                }
            }

            if (blockEntity.isRemoved()) {
                iterator.remove();
                this.blockEntities.remove(blockEntity);
                if (this.isChunkLoaded(blockEntity.getPos())) {
                    this.getChunk(blockEntity.getPos()).removeBlockEntity(blockEntity.getPos());
                }
            }
        }

        this.isTickingBlockEntities = false;
        c_74621486.swap("pendingBlockEntities");
        if (!this.pendingBlockEntities.isEmpty()) {
            for (int k = 0; k < this.pendingBlockEntities.size(); k++) {
                BlockEntity blockEntity2 = this.pendingBlockEntities.get(k);
                if (!blockEntity2.isRemoved()) {
                    if (!this.blockEntities.contains(blockEntity2)) {
                        this.addBlockEntity(blockEntity2);
                    }

                    if (this.isChunkLoaded(blockEntity2.getPos())) {
                        WorldChunk worldChunk = this.getChunk(blockEntity2.getPos());
                        BlockState blockState = worldChunk.getBlockState(blockEntity2.getPos());
                        worldChunk.setBlockEntity(blockEntity2.getPos(), blockEntity2);
                        this.notifyBlockChanged(blockEntity2.getPos(), blockState, blockState, 3);
                    }
                }
            }

            this.pendingBlockEntities.clear();
        }

        c_74621486.pop();
        c_74621486.pop();
    }

    private boolean m_34769605(Entity entity) {
        if (entity.removed) {
            int i = entity.chunkX;
            int j = entity.chunkZ;
            if (entity.inChunk && this.isChunkLoaded(i, j)) {
                this.m_27928573(i, j).removeEntity(entity);
            }

            this.f_43626178.remove(entity);
            this.m_93270146(entity);
            return true;
        } else {
            return false;
        }
    }

    private void m_85130122() {
        this.f_43626178.removeAll(this.f_24483513);

        for (int i = 0; i < this.f_24483513.size(); i++) {
            Entity entity = this.f_24483513.get(i);
            int j = entity.chunkX;
            int k = entity.chunkZ;
            if (entity.inChunk && this.isChunkLoaded(j, k)) {
                this.m_27928573(j, k).removeEntity(entity);
            }
        }

        for (int l = 0; l < this.f_24483513.size(); l++) {
            this.m_93270146(this.f_24483513.get(l));
        }

        this.f_24483513.clear();
    }

    public void m_35277609(WorldChunk worldChunk) {
        worldChunk.setLoaded(false);

        for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
            this.m_73860023(blockEntity);
        }

        for (TypeInstanceMultiMap<Entity> typeInstanceMultiMap : worldChunk.getEntities()) {
            this.m_94055776(typeInstanceMultiMap);
        }
    }

    public void m_94055776(Collection<Entity> collection) {
        this.f_24483513.addAll(collection);
    }

    public void m_73860023(BlockEntity blockEntity) {
        this.f_65056429.add(blockEntity);
    }

    protected void m_67258504() {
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
            this.m_34769605(entity);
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
    public void tickEntity(Entity entity) {
        if (!this.shouldSpawnAnimals() && (entity instanceof AnimalEntity || entity instanceof WaterMobEntity)) {
            entity.remove();
        }

        if (!this.shouldSpawnNpcs() && entity instanceof Npc) {
            entity.remove();
        }

        super.tickEntity(entity);
    }

    @Override
    public void m_45841536(Entity entity) {
        if (!this.shouldSpawnAnimals() && (entity instanceof AnimalEntity || entity instanceof WaterMobEntity)) {
            entity.remove();
        }

        if (!this.shouldSpawnNpcs() && entity instanceof Npc) {
            entity.remove();
        }

        super.m_45841536(entity);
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

    public void m_94503539(WorldSettings worldSettings) {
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

    public void save(@Nullable ProgressListener progressListener, boolean bl, boolean bl2) throws SessionLockException {
        ServerChunkCache serverChunkCache = this.getChunkSource();
        if (!bl2) {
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
        this.m_75538572();
        this.dimension.saveData();
        this.getChunkSource().m_09238577().save();
    }

    public List<Entity> m_85886833(@Nullable EntityType<?> entityType, Predicate<? super Entity> predicate) {
        List<Entity> list = Lists.newArrayList();

        for (Entity entity : this.f_43626178) {
            if ((entityType == null || entity.getType() == entityType) && predicate.test(entity)) {
                list.add(entity);
            }
        }

        return list;
    }

    public <T extends Entity> List<T> m_36639660(Class<? extends T> class_, Predicate<? super T> predicate) {
        List<T> list = Lists.newArrayList();

        for (Entity entity : this.f_43626178) {
            if (class_.isAssignableFrom(entity.getClass()) && predicate.test((T)entity)) {
                list.add((T)entity);
            }
        }

        return list;
    }

    public Object2IntMap<MobCategory> m_19392405() {
        Object2IntMap<MobCategory> object2IntMap = new Object2IntOpenHashMap<>();

        for (Entity entity : this.f_43626178) {
            if (!(entity instanceof MobEntity) || !((MobEntity)entity).isPersistent()) {
                MobCategory mobCategory = entity.getType().getType();
                if (mobCategory != MobCategory.MISC) {
                    object2IntMap.computeInt(mobCategory, (mobCategoryx, integer) -> 1 + (integer == null ? 0 : integer));
                }
            }
        }

        return object2IntMap;
    }

    @Override
    public boolean addEntity(Entity entity) {
        return this.m_54010549(entity, true);
    }

    public boolean m_16914415(Entity entity, boolean bl) {
        return this.m_54010549(entity, bl);
    }

    public void m_26606299(ServerPlayerEntity serverPlayerEntity) {
        this.m_54010549(serverPlayerEntity, true);
    }

    public void m_27906731(ServerPlayerEntity serverPlayerEntity) {
        this.m_54010549(serverPlayerEntity, true);
    }

    public void m_34648100(ServerPlayerEntity serverPlayerEntity) {
        this.m_54010549(serverPlayerEntity, true);
    }

    public void m_82603953(ServerPlayerEntity serverPlayerEntity) {
        this.m_54010549(serverPlayerEntity, true);
    }

    public void m_82460173(Entity entity) {
        this.m_54010549(entity, true);
    }

    private boolean m_54010549(Entity entity, boolean bl) {
        if (!this.canAddEntity(entity)) {
            return false;
        }

        ChunkAccess chunkAccess;
        if (bl) {
            chunkAccess = this.m_62555072(
                MathHelper.floor(entity.x / 16.0),
                MathHelper.floor(entity.z / 16.0),
                ChunkStatus.FULL_CHUNK,
                entity.teleporting || entity instanceof PlayerEntity
            );
            if (!(chunkAccess instanceof WorldChunk)) {
                return false;
            }
        } else {
            chunkAccess = null;
        }

        if (entity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)entity;
            this.players.add(playerEntity);
            this.m_82212843();
        }

        if (chunkAccess != null) {
            chunkAccess.addEntity(entity);
        }

        this.f_43626178.add(entity);
        this.getEntityMap().onEntityAdded(entity);
        if (entity instanceof MobEntity) {
            this.f_30018814.add(((MobEntity)entity).getNavigation());
        }

        this.f_56247673.put(entity.getNetworkId(), entity);
        this.entitiesByUuid.put(entity.getUuid(), entity);
        EnderDragonPart[] enderDragonParts = entity.getParts();
        if (enderDragonParts != null) {
            for (Entity entity2 : enderDragonParts) {
                this.f_56247673.put(entity2.getNetworkId(), entity2);
            }
        }

        return true;
    }

    private boolean canAddEntity(Entity entity) {
        if (entity.removed) {
            LOGGER.warn("Tried to add entity {} but it was marked as removed already", EntityType.getKey(entity.getType()));
            return false;
        }

        UUID uUID = entity.getUuid();
        if (this.entitiesByUuid.containsKey(uUID)) {
            Entity entity2 = this.entitiesByUuid.get(uUID);
            if (this.f_24483513.contains(entity2)) {
                this.f_24483513.remove(entity2);
            } else {
                if (!(entity instanceof PlayerEntity)) {
                    LOGGER.warn("Keeping entity {} that already exists with UUID {}", EntityType.getKey(entity2.getType()), uUID.toString());
                    return false;
                }

                LOGGER.warn("Force-added player with duplicate UUID {}", uUID.toString());
            }

            this.m_53832040(entity2);
        }

        return true;
    }

    @Override
    public void updateBlockMiningProgress(int i, BlockPos blockPos, int j) {
        for (ServerPlayerEntity serverPlayerEntity : this.server.getPlayerManager().getAll()) {
            if (serverPlayerEntity != null && serverPlayerEntity.world == this && serverPlayerEntity.getNetworkId() != i) {
                double d = blockPos.getX() - serverPlayerEntity.x;
                double e = blockPos.getY() - serverPlayerEntity.y;
                double f = blockPos.getZ() - serverPlayerEntity.z;
                if (d * d + e * e + f * f < 1024.0) {
                    serverPlayerEntity.networkHandler.sendPacket(new BlockMiningProgressS2CPacket(i, blockPos, j));
                }
            }
        }
    }

    @Override
    public void playSound(
        @Nullable PlayerEntity playerEntity, double d, double e, double f, SoundEvent soundEvent, SoundCategory soundCategory, float g, float h
    ) {
        this.server
            .getPlayerManager()
            .sendPacket(
                playerEntity, d, e, f, g > 1.0F ? 16.0F * g : 16.0, this.dimension.getType(), new SoundEventS2CPacket(soundEvent, soundCategory, d, e, f, g, h)
            );
    }

    @Override
    public void playSound(@Nullable PlayerEntity playerEntity, Entity entity, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g) {
        this.server
            .getPlayerManager()
            .sendPacket(
                playerEntity,
                entity.x,
                entity.y,
                entity.z,
                f > 1.0F ? 16.0F * f : 16.0,
                this.dimension.getType(),
                new C_58202347(soundEvent, soundCategory, entity, f, g)
            );
    }

    @Override
    public void doGlobalEvent(int i, BlockPos blockPos, int j) {
        this.server.getPlayerManager().sendPacket(new WorldEventS2CPacket(i, blockPos, j, true));
    }

    @Override
    public void doEvent(@Nullable PlayerEntity playerEntity, int i, BlockPos blockPos, int j) {
        this.server
            .getPlayerManager()
            .sendPacket(
                playerEntity, blockPos.getX(), blockPos.getY(), blockPos.getZ(), 64.0, this.dimension.getType(), new WorldEventS2CPacket(i, blockPos, j, false)
            );
    }

    @Override
    public void notifyBlockChanged(BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        this.getChunkSource().m_17007416(blockPos);
        if (this.m_72754944(blockPos, blockState, blockState2)) {
            for (PathNavigation pathNavigation : this.f_30018814) {
                if (pathNavigation != null && !pathNavigation.hasDelayedRecomputation()) {
                    pathNavigation.m_54909136(blockPos);
                }
            }
        }
    }

    private boolean m_72754944(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        VoxelShape voxelShape = blockState.getCollisionShape(this, blockPos);
        VoxelShape voxelShape2 = blockState2.getCollisionShape(this, blockPos);
        return VoxelShapes.overlap(voxelShape, voxelShape2, BooleanOp.NOT_EQUALS);
    }

    public void m_85914574(Entity entity) {
        if (entity.hasPassengers()) {
            entity.yeetPassengers();
        }

        if (entity.isRiding()) {
            entity.stopRiding();
        }

        entity.remove();
        if (entity instanceof PlayerEntity) {
            this.players.remove(entity);
            this.m_82212843();
            this.m_93270146(entity);
        }
    }

    public void m_53832040(Entity entity) {
        entity.setDropContents(false);
        entity.remove();
        if (entity instanceof PlayerEntity) {
            this.players.remove(entity);
            this.m_82212843();
        }

        this.m_34769605(entity);
    }

    protected void m_93270146(Entity entity) {
        this.getEntityMap().onEntityRemoved(entity);
        this.getScoreboard().onEntityRemoved(entity);
        if (entity instanceof MobEntity) {
            this.f_30018814.remove(((MobEntity)entity).getNavigation());
        }

        this.f_56247673.remove(entity.getNetworkId());
        this.entitiesByUuid.remove(entity.getUuid());
        EnderDragonPart[] enderDragonParts = entity.getParts();
        if (enderDragonParts != null) {
            for (Entity entity2 : enderDragonParts) {
                this.f_56247673.remove(entity2.getNetworkId());
            }
        }
    }

    public boolean m_06673757(LightningBoltEntity lightningBoltEntity) {
        this.f_05126744.add(lightningBoltEntity);
        this.server
            .getPlayerManager()
            .sendPacket(
                null,
                lightningBoltEntity.x,
                lightningBoltEntity.y,
                lightningBoltEntity.z,
                512.0,
                this.dimension.getType(),
                new AddGlobalEntityS2CPacket(lightningBoltEntity)
            );
        return true;
    }

    @Override
    public void doEntityEvent(Entity entity, byte b) {
        this.getEntityMap().sendPacketToAll(entity, new EntityEventS2CPacket(entity, b));
    }

    public ServerChunkCache getChunkSource() {
        return (ServerChunkCache)super.getChunkSource();
    }

    @Environment(EnvType.CLIENT)
    public CompletableFuture<WorldChunk> m_93951337(int i, int j, boolean bl) {
        return this.getChunkSource()
            .m_65050384(i, j, ChunkStatus.FULL_CHUNK, bl)
            .thenApply(either -> either.map(chunkAccess -> (WorldChunk)chunkAccess, c_79647026 -> null));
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
    public void close() throws IOException {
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
        return this.f_63102719.m_86365275();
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
    public Entity getEntity(int i) {
        return this.f_56247673.get(i);
    }

    @Nullable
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

    public void m_75538572() throws SessionLockException {
        this.f_63102719.m_34534721();
    }

    public AlphaWorldStorage m_73575718() {
        return this.f_63102719;
    }

    public SavedDataStorage m_56962503() {
        return this.getChunkSource().m_09238577();
    }

    @Nullable
    @Override
    public SavedMapData m_60370760(String string) {
        return this.getServer().getWorld(DimensionType.OVERWORLD).m_56962503().load(() -> new SavedMapData(string), string);
    }

    @Override
    public void m_83496163(SavedMapData savedMapData) {
        this.getServer().getWorld(DimensionType.OVERWORLD).m_56962503().set(savedMapData);
    }

    @Override
    public int m_16217915() {
        return this.getServer().getWorld(DimensionType.OVERWORLD).m_56962503().m_34885892(C_06180052::new, "idcounts").m_81332412();
    }

    @Override
    public void setSpawnPoint(BlockPos blockPos) {
        ChunkPos chunkPos = new ChunkPos(new BlockPos(this.data.getSpawnX(), 0, this.data.getSpawnZ()));
        super.setSpawnPoint(blockPos);
        this.getChunkSource().m_81147796(C_61669465.START, chunkPos, 11, C_75765617.INSTANCE);
        this.getChunkSource().m_94955033(C_61669465.START, new ChunkPos(blockPos), 11, C_75765617.INSTANCE);
    }

    public LongSet m_52868788() {
        SavedForcedChunkData savedForcedChunkData = this.m_56962503().load(SavedForcedChunkData::new, "chunks");
        return savedForcedChunkData != null ? LongSets.unmodifiable(savedForcedChunkData.getForcedChunks()) : LongSets.EMPTY_SET;
    }

    public boolean m_91561475(int i, int j, boolean bl) {
        SavedForcedChunkData savedForcedChunkData = this.m_56962503().m_34885892(SavedForcedChunkData::new, "chunks");
        ChunkPos chunkPos = new ChunkPos(i, j);
        long l = chunkPos.toLong();
        boolean bl2;
        if (bl) {
            bl2 = savedForcedChunkData.getForcedChunks().add(l);
            if (bl2) {
                this.m_27928573(i, j);
            }
        } else {
            bl2 = savedForcedChunkData.getForcedChunks().remove(l);
        }

        savedForcedChunkData.setDirty(bl2);
        if (bl2) {
            this.getChunkSource().m_51642709(chunkPos, bl);
        }

        return bl2;
    }
}

