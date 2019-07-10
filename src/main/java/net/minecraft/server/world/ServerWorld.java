package net.minecraft.server.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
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
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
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
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0971125;
import net.minecraft.unmapped.C_0999955;
import net.minecraft.unmapped.C_1227692;
import net.minecraft.unmapped.C_2992739;
import net.minecraft.unmapped.C_3452584;
import net.minecraft.unmapped.C_4402181;
import net.minecraft.unmapped.C_5142493;
import net.minecraft.unmapped.C_5951389;
import net.minecraft.unmapped.C_5955367;
import net.minecraft.unmapped.C_6360047;
import net.minecraft.unmapped.C_6613945;
import net.minecraft.unmapped.C_6792903;
import net.minecraft.unmapped.C_6863048;
import net.minecraft.unmapped.C_8987975;
import net.minecraft.unmapped.C_9126287;
import net.minecraft.unmapped.C_9200083;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.TypeInstanceMultiMap;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerWorld extends World {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<Entity> f_7188919 = Lists.newArrayList();
    private final Int2ObjectMap<Entity> f_0274293 = new Int2ObjectLinkedOpenHashMap<>();
    private final Map<UUID, Entity> entitiesByUuid = Maps.newHashMap();
    private final Queue<Entity> f_8016715 = Queues.newArrayDeque();
    private final List<ServerPlayerEntity> f_5712471 = Lists.newArrayList();
    boolean f_5228135;
    private final MinecraftServer server;
    private final AlphaWorldStorage f_0577083;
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
    private final Set<PathNavigation> f_8239955 = Sets.newHashSet();
    protected final C_9200083 f_4890990;
    private final ObjectLinkedOpenHashSet<BlockEvent> blockEvents = new ObjectLinkedOpenHashSet<>();
    private boolean ticking;
    @Nullable
    private final C_3452584 f_7328872;

    public ServerWorld(
        MinecraftServer minecraftServer,
        Executor executor,
        AlphaWorldStorage alphaWorldStorage,
        WorldData worldData,
        DimensionType dimensionType,
        C_5142493 c_5142493,
        C_9126287 c_9126287
    ) {
        super(
            worldData,
            dimensionType,
            (world, dimension) -> new ServerChunkCache(
                (ServerWorld)world,
                alphaWorldStorage.m_5319974(),
                alphaWorldStorage.m_4633164(),
                alphaWorldStorage.m_7154661(),
                executor,
                dimension.createChunkGenerator(),
                minecraftServer.getPlayerManager().getChunkViewDistance(),
                c_9126287,
                () -> minecraftServer.getWorld(DimensionType.OVERWORLD).m_3847014()
            ),
            c_5142493,
            false
        );
        this.f_0577083 = alphaWorldStorage;
        this.server = minecraftServer;
        this.portalForcer = new PortalForcer(this);
        this.calculateAmbientDarkness();
        this.initWeather();
        this.getWorldBorder().setMaxSize(minecraftServer.getMaxWorldSize());
        this.f_4890990 = this.m_3847014().m_1589302(() -> new C_9200083(this), C_9200083.m_2403263(this.dimension));
        if (!minecraftServer.isSingleplayer()) {
            this.getData().setDefaultGameMode(minecraftServer.getDefaultGameMode());
        }

        this.f_7328872 = this.dimension.getType() == DimensionType.OVERWORLD ? new C_3452584(this) : null;
    }

    public void tick(BooleanSupplier booleanSupplier) {
        C_5142493 c_5142493 = this.m_6826177();
        this.ticking = true;
        c_5142493.push("world border");
        this.getWorldBorder().tick();
        c_5142493.swap("weather");
        boolean bl = this.isRaining();
        if (this.dimension.hasSkyLight()) {
            if (this.getGameRules().getBoolean(GameRules.DO_WEATHER_CYCLE)) {
                int i = this.data.getClearWeatherTime();
                int j = this.data.getThunderTime();
                int k = this.data.getRainTime();
                boolean bl2 = this.data.isThundering();
                boolean bl3 = this.data.isRaining();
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

                this.data.setThunderTime(j);
                this.data.setRainTime(k);
                this.data.setClearWeatherTime(i);
                this.data.setThundering(bl2);
                this.data.setRaining(bl3);
            }

            this.prevThunder = this.thunder;
            if (this.data.isThundering()) {
                this.thunder = (float)(this.thunder + 0.01);
            } else {
                this.thunder = (float)(this.thunder - 0.01);
            }

            this.thunder = MathHelper.clamp(this.thunder, 0.0F, 1.0F);
            this.prevRain = this.rain;
            if (this.data.isRaining()) {
                this.rain = (float)(this.rain + 0.01);
            } else {
                this.rain = (float)(this.rain - 0.01);
            }

            this.rain = MathHelper.clamp(this.rain, 0.0F, 1.0F);
        }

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

        if (this.getData().isHardcore() && this.getDifficulty() != Difficulty.HARD) {
            this.getData().setDifficulty(Difficulty.HARD);
        }

        if (this.allPlayersSleeping
            && this.f_5712471.stream().noneMatch(serverPlayerEntity -> !serverPlayerEntity.isSpectator() && !serverPlayerEntity.isSleepingLongEnough())) {
            this.allPlayersSleeping = false;
            if (this.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE)) {
                long l = this.data.getTimeOfDay() + 24000L;
                this.setTimeOfDay(l - l % 24000L);
            }

            this.f_5712471.stream().filter(LivingEntity::isSleeping).forEach(serverPlayerEntity -> serverPlayerEntity.wakeUp(false, false, true));
            if (this.getGameRules().getBoolean(GameRules.DO_WEATHER_CYCLE)) {
                this.clearWeather();
            }
        }

        this.calculateAmbientDarkness();
        this.tickTime();
        c_5142493.swap("chunkSource");
        this.getChunkSource().tick(booleanSupplier);
        c_5142493.swap("tickPending");
        if (this.data.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.blockTicks.tick();
            this.fluidTicks.tick();
        }

        c_5142493.swap("portalForcer");
        this.portalForcer.m_5121477(this.getTime());
        c_5142493.swap("raid");
        this.f_4890990.m_2469882();
        if (this.f_7328872 != null) {
            this.f_7328872.m_4717644();
        }

        c_5142493.swap("blockEvents");
        this.doBlockEvents();
        this.ticking = false;
        c_5142493.swap("entities");
        boolean bl4 = !this.f_5712471.isEmpty() || !this.m_3021222().isEmpty();
        if (bl4) {
            this.resetIdleTimeout();
        }

        if (bl4 || this.idleTimeout++ < 300) {
            this.dimension.tick();
            c_5142493.push("global");

            for (int m = 0; m < this.f_7188919.size(); m++) {
                Entity entity = this.f_7188919.get(m);
                this.m_2655572(entityx -> {
                    entityx.ticks++;
                    entityx.tick();
                }, entity);
                if (entity.removed) {
                    this.f_7188919.remove(m--);
                }
            }

            c_5142493.swap("regular");
            this.f_5228135 = true;
            ObjectIterator<Entry<Entity>> objectIterator = this.f_0274293.int2ObjectEntrySet().iterator();

            while (objectIterator.hasNext()) {
                Entry<Entity> entry = objectIterator.next();
                Entity entity2 = entry.getValue();
                Entity entity3 = entity2.getMount();
                if (!this.server.shouldSpawnAnimals() && (entity2 instanceof AnimalEntity || entity2 instanceof WaterMobEntity)) {
                    entity2.remove();
                }

                if (!this.server.shouldSpawnNpcs() && entity2 instanceof Npc) {
                    entity2.remove();
                }

                if (entity3 != null) {
                    if (!entity3.removed && entity3.hasPassenger(entity2)) {
                        continue;
                    }

                    entity2.stopRiding();
                }

                c_5142493.push("tick");
                if (!entity2.removed && !(entity2 instanceof EnderDragonPart)) {
                    this.m_2655572(this::m_0353329, entity2);
                }

                c_5142493.pop();
                c_5142493.push("remove");
                if (entity2.removed) {
                    this.m_6548704(entity2);
                    objectIterator.remove();
                    this.m_6513038(entity2);
                }

                c_5142493.pop();
            }

            this.f_5228135 = false;

            Entity entity4;
            while ((entity4 = this.f_8016715.poll()) != null) {
                this.m_0148025(entity4);
            }

            c_5142493.pop();
            this.m_8255722();
        }

        c_5142493.pop();
    }

    public void m_0004286(WorldChunk worldChunk, int i) {
        ChunkPos chunkPos = worldChunk.getPos();
        boolean bl = this.isRaining();
        int j = chunkPos.getMinBlockPosX();
        int k = chunkPos.getMinBlockPosZ();
        C_5142493 c_5142493 = this.m_6826177();
        c_5142493.push("thunder");
        if (bl && this.isThundering() && this.random.nextInt(100000) == 0) {
            BlockPos blockPos = this.m_3452485(this.m_8333258(j, 0, k, 15));
            if (this.isRaining(blockPos)) {
                LocalDifficulty localDifficulty = this.getLocalDifficulty(blockPos);
                boolean bl2 = this.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING) && this.random.nextDouble() < localDifficulty.get() * 0.01;
                if (bl2) {
                    SkeletonHorseEntity skeletonHorseEntity = EntityType.SKELETON_HORSE.create(this);
                    skeletonHorseEntity.setIsTrap(true);
                    skeletonHorseEntity.setBreedingAge(0);
                    skeletonHorseEntity.setPosition(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                    this.addEntity(skeletonHorseEntity);
                }

                this.m_9623963(new LightningBoltEntity(this, blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, bl2));
            }
        }

        c_5142493.swap("iceandsnow");
        if (this.random.nextInt(16) == 0) {
            BlockPos blockPos2 = this.getHeight(HeightMap.Type.MOTION_BLOCKING, this.m_8333258(j, 0, k, 15));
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

        c_5142493.swap("tickBlocks");
        if (i > 0) {
            for (WorldChunkSection worldChunkSection : worldChunk.getSections()) {
                if (worldChunkSection != WorldChunk.EMPTY && worldChunkSection.isRandomlyTicking()) {
                    int l = worldChunkSection.getOffsetY();

                    for (int m = 0; m < i; m++) {
                        BlockPos blockPos4 = this.m_8333258(j, l, k, 15);
                        c_5142493.push("randomTick");
                        BlockState blockState = worldChunkSection.getBlockState(blockPos4.getX() - j, blockPos4.getY() - l, blockPos4.getZ() - k);
                        if (blockState.ticksRandomly()) {
                            blockState.randomTick(this, blockPos4, this.random);
                        }

                        FluidState fluidState = worldChunkSection.getFluidState(blockPos4.getX() - j, blockPos4.getY() - l, blockPos4.getZ() - k);
                        if (fluidState.ticksRandomly()) {
                            fluidState.randomTick(this, blockPos4, this.random);
                        }

                        c_5142493.pop();
                    }
                }
            }
        }

        c_5142493.pop();
    }

    protected BlockPos m_3452485(BlockPos blockPos) {
        BlockPos blockPos2 = this.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos);
        Box box = new Box(blockPos2, new BlockPos(blockPos2.getX(), this.getHeight(), blockPos2.getZ())).expand(3.0);
        List<LivingEntity> list = this.m_1263396(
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

    public void m_7705847() {
        this.allPlayersSleeping = false;
        if (!this.f_5712471.isEmpty()) {
            int i = 0;
            int j = 0;

            for (ServerPlayerEntity serverPlayerEntity : this.f_5712471) {
                if (serverPlayerEntity.isSpectator()) {
                    i++;
                } else if (serverPlayerEntity.isSleeping()) {
                    j++;
                }
            }

            this.allPlayersSleeping = j > 0 && j >= this.f_5712471.size() - i;
        }
    }

    public ServerScoreboard getScoreboard() {
        return this.server.getScoreboard();
    }

    private void clearWeather() {
        this.data.setRainTime(0);
        this.data.setRaining(false);
        this.data.setThunderTime(0);
        this.data.setThundering(false);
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

    public void resetIdleTimeout() {
        this.idleTimeout = 0;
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

    public void m_0353329(Entity entity) {
        if (entity instanceof PlayerEntity || this.getChunkSource().m_9814056(entity)) {
            entity.prevX = entity.x;
            entity.prevY = entity.y;
            entity.prevZ = entity.z;
            entity.lastYaw = entity.yaw;
            entity.lastPitch = entity.pitch;
            if (entity.inChunk) {
                entity.ticks++;
                this.m_6826177().push(() -> Registry.ENTITY_TYPE.getKey(entity.getType()).toString());
                entity.tick();
                this.m_6826177().pop();
            }

            this.m_3493995(entity);
            if (entity.inChunk) {
                for (Entity entity2 : entity.getPassengers()) {
                    this.m_2173434(entity, entity2);
                }
            }
        }
    }

    public void m_2173434(Entity entity, Entity entity2) {
        if (entity2.removed || entity2.getMount() != entity) {
            entity2.stopRiding();
        } else if (entity2 instanceof PlayerEntity || this.getChunkSource().m_9814056(entity2)) {
            entity2.prevX = entity2.x;
            entity2.prevY = entity2.y;
            entity2.prevZ = entity2.z;
            entity2.lastYaw = entity2.yaw;
            entity2.lastPitch = entity2.pitch;
            if (entity2.inChunk) {
                entity2.ticks++;
                entity2.rideTick();
            }

            this.m_3493995(entity2);
            if (entity2.inChunk) {
                for (Entity entity3 : entity2.getPassengers()) {
                    this.m_2173434(entity2, entity3);
                }
            }
        }
    }

    public void m_3493995(Entity entity) {
        this.m_6826177().push("chunkCheck");
        int i = MathHelper.floor(entity.x / 16.0);
        int j = MathHelper.floor(entity.y / 16.0);
        int k = MathHelper.floor(entity.z / 16.0);
        if (!entity.inChunk || entity.chunkX != i || entity.chunkY != j || entity.chunkZ != k) {
            if (entity.inChunk && this.isChunkLoaded(entity.chunkX, entity.chunkZ)) {
                this.m_0668165(entity.chunkX, entity.chunkZ).removeEntity(entity, entity.chunkY);
            }

            if (!entity.resetTeleported() && !this.isChunkLoaded(i, k)) {
                entity.inChunk = false;
            } else {
                this.m_0668165(i, k).addEntity(entity);
            }
        }

        this.m_6826177().pop();
    }

    @Override
    public boolean canModify(PlayerEntity playerEntity, BlockPos blockPos) {
        return !this.server.isSpawnProtected(this, blockPos, playerEntity) && this.getWorldBorder().contains(blockPos);
    }

    public void m_4018030(WorldSettings worldSettings) {
        if (!this.dimension.hasSpawnPoint()) {
            this.data.setSpawnPoint(BlockPos.ORIGIN.up(this.chunkSource.getGenerator().m_8170306()));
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

            this.data.setSpawnPoint(chunkPos.getBlockPos().add(8, this.chunkSource.getGenerator().m_8170306(), 8));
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
        BonusChestFeature bonusChestFeature = Feature.f_9129678;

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

            serverChunkCache.m_3054615(bl);
        }
    }

    protected void saveData() throws SessionLockException {
        this.m_9613882();
        this.dimension.saveData();
        this.getChunkSource().m_8121453().save();
    }

    public List<Entity> m_2635271(@Nullable EntityType<?> entityType, Predicate<? super Entity> predicate) {
        List<Entity> list = Lists.newArrayList();
        ServerChunkCache serverChunkCache = this.getChunkSource();

        for (Entity entity : this.f_0274293.values()) {
            if ((entityType == null || entity.getType() == entityType)
                && serverChunkCache.m_1631706(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4)
                && predicate.test(entity)) {
                list.add(entity);
            }
        }

        return list;
    }

    public List<EnderDragonEntity> m_6656723() {
        List<EnderDragonEntity> list = Lists.newArrayList();

        for (Entity entity : this.f_0274293.values()) {
            if (entity instanceof EnderDragonEntity && entity.isAlive()) {
                list.add((EnderDragonEntity)entity);
            }
        }

        return list;
    }

    public List<ServerPlayerEntity> m_4312110(Predicate<? super ServerPlayerEntity> predicate) {
        List<ServerPlayerEntity> list = Lists.newArrayList();

        for (ServerPlayerEntity serverPlayerEntity : this.f_5712471) {
            if (predicate.test(serverPlayerEntity)) {
                list.add(serverPlayerEntity);
            }
        }

        return list;
    }

    @Nullable
    public ServerPlayerEntity m_2083645() {
        List<ServerPlayerEntity> list = this.m_4312110(LivingEntity::isAlive);
        return list.isEmpty() ? null : list.get(this.random.nextInt(list.size()));
    }

    public Object2IntMap<MobCategory> m_4786041() {
        Object2IntMap<MobCategory> object2IntMap = new Object2IntOpenHashMap<>();

        for (Entity entity : this.f_0274293.values()) {
            if (entity instanceof MobEntity) {
                MobEntity mobEntity = (MobEntity)entity;
                if (mobEntity.isPersistent() || mobEntity.m_1865126()) {
                    continue;
                }
            }

            MobCategory mobCategory = entity.getType().getType();
            if (mobCategory != MobCategory.f_4501862 && this.getChunkSource().m_1245526(entity)) {
                object2IntMap.mergeInt(mobCategory, 1, Integer::sum);
            }
        }

        return object2IntMap;
    }

    @Override
    public boolean addEntity(Entity entity) {
        return this.canAddEntity(entity);
    }

    public boolean m_9634152(Entity entity) {
        return this.canAddEntity(entity);
    }

    public void m_5061525(Entity entity) {
        boolean bl = entity.teleporting;
        entity.teleporting = true;
        this.m_9634152(entity);
        entity.teleporting = bl;
        this.m_3493995(entity);
    }

    public void m_5206399(ServerPlayerEntity serverPlayerEntity) {
        this.m_7871031(serverPlayerEntity);
        this.m_3493995(serverPlayerEntity);
    }

    public void m_7312114(ServerPlayerEntity serverPlayerEntity) {
        this.m_7871031(serverPlayerEntity);
        this.m_3493995(serverPlayerEntity);
    }

    public void m_1347312(ServerPlayerEntity serverPlayerEntity) {
        this.m_7871031(serverPlayerEntity);
    }

    public void m_9622625(ServerPlayerEntity serverPlayerEntity) {
        this.m_7871031(serverPlayerEntity);
    }

    private void m_7871031(ServerPlayerEntity serverPlayerEntity) {
        Entity entity = this.entitiesByUuid.get(serverPlayerEntity.getUuid());
        if (entity != null) {
            LOGGER.warn("Force-added player with duplicate UUID {}", serverPlayerEntity.getUuid().toString());
            entity.m_4210690();
            this.m_9375965((ServerPlayerEntity)entity);
        }

        this.f_5712471.add(serverPlayerEntity);
        this.m_7705847();
        ChunkAccess chunkAccess = this.m_4529093(
            MathHelper.floor(serverPlayerEntity.x / 16.0), MathHelper.floor(serverPlayerEntity.z / 16.0), ChunkStatus.FULL_CHUNK, true
        );
        if (chunkAccess instanceof WorldChunk) {
            chunkAccess.addEntity(serverPlayerEntity);
        }

        this.m_0148025(serverPlayerEntity);
    }

    private boolean canAddEntity(Entity entity) {
        if (entity.removed) {
            LOGGER.warn("Tried to add entity {} but it was marked as removed already", EntityType.getKey(entity.getType()));
            return false;
        }

        if (this.m_1789660(entity)) {
            return false;
        }

        ChunkAccess chunkAccess = this.m_4529093(
            MathHelper.floor(entity.x / 16.0), MathHelper.floor(entity.z / 16.0), ChunkStatus.FULL_CHUNK, entity.teleporting
        );
        if (!(chunkAccess instanceof WorldChunk)) {
            return false;
        }

        chunkAccess.addEntity(entity);
        this.m_0148025(entity);
        return true;
    }

    public boolean m_6413919(Entity entity) {
        if (this.m_1789660(entity)) {
            return false;
        }

        this.m_0148025(entity);
        return true;
    }

    private boolean m_1789660(Entity entity) {
        Entity entity2 = this.entitiesByUuid.get(entity.getUuid());
        if (entity2 == null) {
            return false;
        }

        LOGGER.warn("Keeping entity {} that already exists with UUID {}", EntityType.getKey(entity2.getType()), entity.getUuid().toString());
        return true;
    }

    public void m_8023272(WorldChunk worldChunk) {
        this.f_2379447.addAll(worldChunk.getBlockEntities().values());
        TypeInstanceMultiMap[] var2 = worldChunk.getEntities();
        int var3 = var2.length;

        for (int var4 = 0; var4 < var3; var4++) {
            for (Entity entity : var2[var4]) {
                if (!(entity instanceof ServerPlayerEntity)) {
                    if (this.f_5228135) {
                        throw new IllegalStateException("Removing entity while ticking!");
                    }

                    this.f_0274293.remove(entity.getNetworkId());
                    this.m_6513038(entity);
                }
            }
        }
    }

    public void m_6513038(Entity entity) {
        if (entity instanceof EnderDragonEntity) {
            for (EnderDragonPart enderDragonPart : ((EnderDragonEntity)entity).m_4042199()) {
                enderDragonPart.remove();
            }
        }

        this.entitiesByUuid.remove(entity.getUuid());
        this.getChunkSource().m_5449126(entity);
        if (entity instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;
            this.f_5712471.remove(serverPlayerEntity);
        }

        this.getScoreboard().onEntityRemoved(entity);
        if (entity instanceof MobEntity) {
            this.f_8239955.remove(((MobEntity)entity).getNavigation());
        }
    }

    private void m_0148025(Entity entity) {
        if (this.f_5228135) {
            this.f_8016715.add(entity);
        } else {
            this.f_0274293.put(entity.getNetworkId(), entity);
            if (entity instanceof EnderDragonEntity) {
                for (EnderDragonPart enderDragonPart : ((EnderDragonEntity)entity).m_4042199()) {
                    this.f_0274293.put(enderDragonPart.getNetworkId(), enderDragonPart);
                }
            }

            this.entitiesByUuid.put(entity.getUuid(), entity);
            this.getChunkSource().m_2128961(entity);
            if (entity instanceof MobEntity) {
                this.f_8239955.add(((MobEntity)entity).getNavigation());
            }
        }
    }

    public void m_5094250(Entity entity) {
        if (this.f_5228135) {
            throw new IllegalStateException("Removing entity while ticking!");
        }

        this.m_6548704(entity);
        this.f_0274293.remove(entity.getNetworkId());
        this.m_6513038(entity);
    }

    private void m_6548704(Entity entity) {
        ChunkAccess chunkAccess = this.m_4529093(entity.chunkX, entity.chunkZ, ChunkStatus.FULL_CHUNK, false);
        if (chunkAccess instanceof WorldChunk) {
            ((WorldChunk)chunkAccess).removeEntity(entity);
        }
    }

    public void m_9375965(ServerPlayerEntity serverPlayerEntity) {
        serverPlayerEntity.remove();
        this.m_5094250(serverPlayerEntity);
        this.m_7705847();
    }

    public void m_9623963(LightningBoltEntity lightningBoltEntity) {
        this.f_7188919.add(lightningBoltEntity);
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
                new C_5955367(soundEvent, soundCategory, entity, f, g)
            );
    }

    @Override
    public void doGlobalEvent(int i, BlockPos blockPos, int j) {
        this.server.getPlayerManager().sendPacket(new WorldEventS2CPacket(i, blockPos, j, true));
    }

    @Override
    public void m_7298518(@Nullable PlayerEntity playerEntity, int i, BlockPos blockPos, int j) {
        this.server
            .getPlayerManager()
            .sendPacket(
                playerEntity, blockPos.getX(), blockPos.getY(), blockPos.getZ(), 64.0, this.dimension.getType(), new WorldEventS2CPacket(i, blockPos, j, false)
            );
    }

    @Override
    public void notifyBlockChanged(BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        this.getChunkSource().m_4669967(blockPos);
        VoxelShape voxelShape = blockState.getCollisionShape(this, blockPos);
        VoxelShape voxelShape2 = blockState2.getCollisionShape(this, blockPos);
        if (VoxelShapes.overlap(voxelShape, voxelShape2, BooleanOp.NOT_EQUALS)) {
            for (PathNavigation pathNavigation : this.f_8239955) {
                if (!pathNavigation.hasDelayedRecomputation()) {
                    pathNavigation.m_0981076(blockPos);
                }
            }
        }
    }

    @Override
    public void doEntityEvent(Entity entity, byte b) {
        this.getChunkSource().m_0675996(entity, new EntityEventS2CPacket(entity, b));
    }

    public ServerChunkCache getChunkSource() {
        return (ServerChunkCache)super.getChunkSource();
    }

    @Override
    public Explosion explode(
        @Nullable Entity entity, DamageSource damageSource, double d, double e, double f, float g, boolean bl, Explosion.C_0195050 c_0195050
    ) {
        Explosion explosion = new Explosion(this, entity, d, e, f, g, bl, c_0195050);
        if (damageSource != null) {
            explosion.setDamageSource(damageSource);
        }

        explosion.damageEntities();
        explosion.damageBlocks(false);
        if (c_0195050 == Explosion.C_0195050.f_7485344) {
            explosion.clearDamagedBlocks();
        }

        for (ServerPlayerEntity serverPlayerEntity : this.f_5712471) {
            if (serverPlayerEntity.squaredDistanceTo(d, e, f) < 4096.0) {
                serverPlayerEntity.networkHandler
                    .sendPacket(new ExplosionS2CPacket(d, e, f, g, explosion.getDamagedBlocks(), explosion.getDamagedPlayers().get(serverPlayerEntity)));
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

    public PortalForcer getPortalForcer() {
        return this.portalForcer;
    }

    public StructureManager getStructureManager() {
        return this.f_0577083.m_7154661();
    }

    public <T extends ParticleOptions> int addParticle(T particleOptions, double d, double e, double f, int i, double g, double h, double j, double k) {
        ParticleS2CPacket particleS2CPacket = new ParticleS2CPacket(
            particleOptions, false, (float)d, (float)e, (float)f, (float)g, (float)h, (float)j, (float)k, i
        );
        int l = 0;

        for (int m = 0; m < this.f_5712471.size(); m++) {
            ServerPlayerEntity serverPlayerEntity = this.f_5712471.get(m);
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
        } else {
            BlockPos blockPos = serverPlayerEntity.getSourceBlockPos();
            if (blockPos.m_6350174(new Vec3d(d, e, f), bl ? 512.0 : 32.0)) {
                serverPlayerEntity.networkHandler.sendPacket(packet);
                return true;
            } else {
                return false;
            }
        }
    }

    @Nullable
    @Override
    public Entity getEntity(int i) {
        return this.f_0274293.get(i);
    }

    @Nullable
    public Entity getEntity(UUID uUID) {
        return this.entitiesByUuid.get(uUID);
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(String string, BlockPos blockPos, int i, boolean bl) {
        return this.getChunkSource().getGenerator().m_9732051(this, string, blockPos, i, bl);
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
        this.data.m_3881893().m_4045150(this.server, l);
    }

    @Override
    public boolean m_4213525() {
        return this.savingDisabled;
    }

    public void m_9613882() throws SessionLockException {
        this.f_0577083.m_8310025();
    }

    public AlphaWorldStorage m_6545005() {
        return this.f_0577083;
    }

    public SavedDataStorage m_3847014() {
        return this.getChunkSource().m_8121453();
    }

    @Nullable
    @Override
    public SavedMapData m_0073212(String string) {
        return this.getServer().getWorld(DimensionType.OVERWORLD).m_3847014().m_6380209(() -> new SavedMapData(string), string);
    }

    @Override
    public void m_1467403(SavedMapData savedMapData) {
        this.getServer().getWorld(DimensionType.OVERWORLD).m_3847014().set(savedMapData);
    }

    @Override
    public int m_8426500() {
        return this.getServer().getWorld(DimensionType.OVERWORLD).m_3847014().m_1589302(C_6613945::new, "idcounts").m_0220374();
    }

    @Override
    public void setSpawnPoint(BlockPos blockPos) {
        ChunkPos chunkPos = new ChunkPos(new BlockPos(this.data.getSpawnX(), 0, this.data.getSpawnZ()));
        super.setSpawnPoint(blockPos);
        this.getChunkSource().m_0228457(C_0971125.f_6381679, chunkPos, 11, C_8987975.f_8720562);
        this.getChunkSource().m_2807050(C_0971125.f_6381679, new ChunkPos(blockPos), 11, C_8987975.f_8720562);
    }

    public LongSet m_3021222() {
        SavedForcedChunkData savedForcedChunkData = this.m_3847014().m_6380209(SavedForcedChunkData::new, "chunks");
        return savedForcedChunkData != null ? LongSets.unmodifiable(savedForcedChunkData.getForcedChunks()) : LongSets.EMPTY_SET;
    }

    public boolean m_1016131(int i, int j, boolean bl) {
        SavedForcedChunkData savedForcedChunkData = this.m_3847014().m_1589302(SavedForcedChunkData::new, "chunks");
        ChunkPos chunkPos = new ChunkPos(i, j);
        long l = chunkPos.toLong();
        boolean bl2;
        if (bl) {
            bl2 = savedForcedChunkData.getForcedChunks().add(l);
            if (bl2) {
                this.m_0668165(i, j);
            }
        } else {
            bl2 = savedForcedChunkData.getForcedChunks().remove(l);
        }

        savedForcedChunkData.setDirty(bl2);
        if (bl2) {
            this.getChunkSource().m_5359146(chunkPos, bl);
        }

        return bl2;
    }

    @Override
    public List<ServerPlayerEntity> m_2450655() {
        return this.f_5712471;
    }

    @Override
    public void m_4928540(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        Optional<C_4402181> optional = C_4402181.m_7419381(blockState);
        Optional<C_4402181> optional2 = C_4402181.m_7419381(blockState2);
        if (!Objects.equals(optional, optional2)) {
            BlockPos blockPos2 = blockPos.immutable();
            optional.ifPresent(c_4402181 -> this.getServer().execute(() -> {
                this.m_4612032().m_9396955(blockPos2);
                C_2992739.m_3370770(this, blockPos2);
            }));
            optional2.ifPresent(c_4402181 -> this.getServer().execute(() -> {
                this.m_4612032().m_1809123(blockPos2, c_4402181);
                C_2992739.m_4161291(this, blockPos2);
            }));
        }
    }

    public C_6863048 m_4612032() {
        return this.getChunkSource().m_9273838();
    }

    public boolean m_9130187(BlockPos blockPos) {
        return this.m_5492750(blockPos, 1);
    }

    public boolean m_1818343(SectionPos sectionPos) {
        return this.m_9130187(sectionPos.center());
    }

    public boolean m_5492750(BlockPos blockPos, int i) {
        return i > 6 ? false : this.m_9585678(SectionPos.of(blockPos)) <= i;
    }

    public int m_9585678(SectionPos sectionPos) {
        return this.m_4612032().m_2247199(sectionPos);
    }

    public C_9200083 m_5655012() {
        return this.f_4890990;
    }

    @Nullable
    public C_1227692 m_9692470(BlockPos blockPos) {
        return this.f_4890990.m_9556041(blockPos, 9216);
    }

    public boolean m_7571392(BlockPos blockPos) {
        return this.m_9692470(blockPos) != null;
    }

    public void m_5683213(C_0999955 c_0999955, Entity entity, C_6360047 c_6360047) {
        c_6360047.m_8071875(c_0999955, entity);
    }

    public void m_1436982(Path path) throws IOException {
        C_6792903 c_6792903 = this.getChunkSource().f_0774654;

        try (Writer writer = Files.newBufferedWriter(path.resolve("stats.txt"))) {
            writer.write(String.format("spawning_chunks: %d\n", c_6792903.m_5233415().m_7778878()));

            for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<MobCategory> entry : this.m_4786041().object2IntEntrySet()) {
                writer.write(String.format("spawn_count.%s: %d\n", entry.getKey().m_0656625(), entry.getIntValue()));
            }

            writer.write(String.format("entities: %d\n", this.f_0274293.size()));
            writer.write(String.format("block_entities: %d\n", this.blockEntities.size()));
            writer.write(String.format("block_ticks: %d\n", this.getBlockTicks().m_5965306()));
            writer.write(String.format("fluid_ticks: %d\n", this.getFluidTicks().m_5965306()));
            writer.write("distance_manager: " + c_6792903.m_5233415().m_8262870() + "\n");
            writer.write(String.format("pending_tasks: %d\n", this.getChunkSource().m_6390367()));
        }

        CrashReport crashReport = new CrashReport("Level dump", new Exception("dummy"));
        this.populateCrashReport(crashReport);

        try (Writer writer2 = Files.newBufferedWriter(path.resolve("example_crash.txt"))) {
            writer2.write(crashReport.build());
        }

        Path path2 = path.resolve("chunks.csv");

        try (Writer writer3 = Files.newBufferedWriter(path2)) {
            c_6792903.m_2640555(writer3);
        }

        Path path3 = path.resolve("entities.csv");

        try (Writer writer4 = Files.newBufferedWriter(path3)) {
            m_7004709(writer4, this.f_0274293.values());
        }

        Path path4 = path.resolve("global_entities.csv");

        try (Writer writer5 = Files.newBufferedWriter(path4)) {
            m_7004709(writer5, this.f_7188919);
        }

        Path path5 = path.resolve("block_entities.csv");

        try (Writer writer6 = Files.newBufferedWriter(path5)) {
            this.m_9945673(writer6);
        }
    }

    private static void m_7004709(Writer writer, Iterable<Entity> iterable) throws IOException {
        C_5951389 c_5951389 = C_5951389.m_2502970()
            .m_9501310("x")
            .m_9501310("y")
            .m_9501310("z")
            .m_9501310("uuid")
            .m_9501310("type")
            .m_9501310("alive")
            .m_9501310("display_name")
            .m_9501310("custom_name")
            .m_1763126(writer);

        for (Entity entity : iterable) {
            Text text = entity.getCustomName();
            Text text2 = entity.getDisplayName();
            c_5951389.m_7386795(
                entity.x,
                entity.y,
                entity.z,
                entity.getUuid(),
                Registry.ENTITY_TYPE.getKey(entity.getType()),
                entity.isAlive(),
                text2.getString(),
                text != null ? text.getString() : null
            );
        }
    }

    private void m_9945673(Writer writer) throws IOException {
        C_5951389 c_5951389 = C_5951389.m_2502970().m_9501310("x").m_9501310("y").m_9501310("z").m_9501310("type").m_1763126(writer);

        for (BlockEntity blockEntity : this.blockEntities) {
            BlockPos blockPos = blockEntity.getPos();
            c_5951389.m_7386795(blockPos.getX(), blockPos.getY(), blockPos.getZ(), Registry.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType()));
        }
    }
}

