package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintCache;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Cursor3D;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagContainer;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.EmptyTickList;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.TickList;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.Scoreboard;

@Environment(EnvType.CLIENT)
public class ClientLevel extends Level {
    private final Int2ObjectMap<Entity> entitiesById = new Int2ObjectOpenHashMap<>();
    private final ClientPacketListener connection;
    private final LevelRenderer levelRenderer;
    private final ClientLevel.ClientLevelData clientLevelData;
    private final DimensionSpecialEffects effects;
    private final Minecraft minecraft = Minecraft.getInstance();
    private final List<AbstractClientPlayer> players = Lists.newArrayList();
    private Scoreboard scoreboard = new Scoreboard();
    private final Map<String, MapItemSavedData> mapData = Maps.newHashMap();
    private int skyFlashTime;
    private final Object2ObjectArrayMap<ColorResolver, BlockTintCache> tintCaches = Util.make(new Object2ObjectArrayMap<>(3), object2ObjectArrayMap -> {
        object2ObjectArrayMap.put(BiomeColors.GRASS_COLOR_RESOLVER, new BlockTintCache());
        object2ObjectArrayMap.put(BiomeColors.FOLIAGE_COLOR_RESOLVER, new BlockTintCache());
        object2ObjectArrayMap.put(BiomeColors.WATER_COLOR_RESOLVER, new BlockTintCache());
    });
    private final ClientChunkCache chunkSource;

    public ClientLevel(
        ClientPacketListener clientPacketListener,
        ClientLevel.ClientLevelData clientLevelData,
        ResourceKey<Level> resourceKey,
        DimensionType dimensionType,
        int i,
        Supplier<ProfilerFiller> supplier,
        LevelRenderer levelRenderer,
        boolean bl,
        long l
    ) {
        super(clientLevelData, resourceKey, dimensionType, supplier, true, bl, l);
        this.connection = clientPacketListener;
        this.chunkSource = new ClientChunkCache(this, i);
        this.clientLevelData = clientLevelData;
        this.levelRenderer = levelRenderer;
        this.effects = DimensionSpecialEffects.forType(dimensionType);
        this.setDefaultSpawnPos(new BlockPos(8, 64, 8), 0.0F);
        this.updateSkyBrightness();
        this.prepareWeather();
    }

    public DimensionSpecialEffects effects() {
        return this.effects;
    }

    /**
     * Runs a single tick for the world
     */
    public void tick(BooleanSupplier hasTimeLeft) {
        this.getWorldBorder().tick();
        this.tickTime();
        this.getProfiler().push("blocks");
        this.chunkSource.tick(hasTimeLeft);
        this.getProfiler().pop();
    }

    private void tickTime() {
        this.setGameTime(this.levelData.getGameTime() + 1L);
        if (this.levelData.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
            this.setDayTime(this.levelData.getDayTime() + 1L);
        }
    }

    public void setGameTime(long time) {
        this.clientLevelData.setGameTime(time);
    }

    /**
     * Sets the world time.
     */
    public void setDayTime(long time) {
        if (time < 0L) {
            time = -time;
            this.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, null);
        } else {
            this.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true, null);
        }

        this.clientLevelData.setDayTime(time);
    }

    public Iterable<Entity> entitiesForRendering() {
        return this.entitiesById.values();
    }

    public void tickEntities() {
        ProfilerFiller profilerFiller = this.getProfiler();
        profilerFiller.push("entities");
        ObjectIterator<Entry<Entity>> objectIterator = this.entitiesById.int2ObjectEntrySet().iterator();

        while (objectIterator.hasNext()) {
            Entry<Entity> entry = objectIterator.next();
            Entity entity = entry.getValue();
            if (!entity.isPassenger()) {
                profilerFiller.push("tick");
                if (!entity.removed) {
                    this.guardEntityTick(this::tickNonPassenger, entity);
                }

                profilerFiller.pop();
                profilerFiller.push("remove");
                if (entity.removed) {
                    objectIterator.remove();
                    this.onEntityRemoved(entity);
                }

                profilerFiller.pop();
            }
        }

        this.tickBlockEntities();
        profilerFiller.pop();
    }

    public void tickNonPassenger(Entity entity) {
        if (!(entity instanceof Player) && !this.getChunkSource().isEntityTickingChunk(entity)) {
            this.updateChunkPos(entity);
        } else {
            entity.setPosAndOldPos(entity.getX(), entity.getY(), entity.getZ());
            entity.yRotO = entity.yRot;
            entity.xRotO = entity.xRot;
            if (entity.inChunk || entity.isSpectator()) {
                entity.tickCount++;
                this.getProfiler().push(() -> Registry.ENTITY_TYPE.getKey(entity.getType()).toString());
                entity.tick();
                this.getProfiler().pop();
            }

            this.updateChunkPos(entity);
            if (entity.inChunk) {
                for (Entity entity2 : entity.getPassengers()) {
                    this.tickPassenger(entity, entity2);
                }
            }
        }
    }

    public void tickPassenger(Entity mount, Entity rider) {
        if (rider.removed || rider.getVehicle() != mount) {
            rider.stopRiding();
        } else if (rider instanceof Player || this.getChunkSource().isEntityTickingChunk(rider)) {
            rider.setPosAndOldPos(rider.getX(), rider.getY(), rider.getZ());
            rider.yRotO = rider.yRot;
            rider.xRotO = rider.xRot;
            if (rider.inChunk) {
                rider.tickCount++;
                rider.rideTick();
            }

            this.updateChunkPos(rider);
            if (rider.inChunk) {
                for (Entity entity : rider.getPassengers()) {
                    this.tickPassenger(rider, entity);
                }
            }
        }
    }

    private void updateChunkPos(Entity entity) {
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

    public void unload(LevelChunk chunk) {
        this.blockEntitiesToUnload.addAll(chunk.getBlockEntities().values());
        this.chunkSource.getLightEngine().enableLightSources(chunk.getPos(), false);
    }

    public void onChunkLoaded(int i, int j) {
        this.tintCaches.forEach((colorResolver, blockTintCache) -> blockTintCache.invalidateForChunk(i, j));
    }

    public void clearTintCaches() {
        this.tintCaches.forEach((colorResolver, blockTintCache) -> blockTintCache.invalidateAll());
    }

    @Override
    public boolean hasChunk(int chunkX, int chunkZ) {
        return true;
    }

    public int getEntityCount() {
        return this.entitiesById.size();
    }

    public void addPlayer(int playerId, AbstractClientPlayer playerEntity) {
        this.addEntity(playerId, playerEntity);
        this.players.add(playerEntity);
    }

    public void putNonPlayerEntity(int entityId, Entity entityToSpawn) {
        this.addEntity(entityId, entityToSpawn);
    }

    private void addEntity(int entityId, Entity entityToSpawn) {
        this.removeEntity(entityId);
        this.entitiesById.put(entityId, entityToSpawn);
        this.getChunkSource()
            .getChunk(Mth.floor(entityToSpawn.getX() / 16.0), Mth.floor(entityToSpawn.getZ() / 16.0), ChunkStatus.FULL, true)
            .addEntity(entityToSpawn);
    }

    public void removeEntity(int i) {
        Entity entity = this.entitiesById.remove(i);
        if (entity != null) {
            entity.remove();
            this.onEntityRemoved(entity);
        }
    }

    private void onEntityRemoved(Entity entity) {
        entity.unRide();
        if (entity.inChunk) {
            this.getChunk(entity.xChunk, entity.zChunk).removeEntity(entity);
        }

        this.players.remove(entity);
    }

    public void reAddEntitiesToChunk(LevelChunk levelChunk) {
        for (Entry<Entity> entry : this.entitiesById.int2ObjectEntrySet()) {
            Entity entity = entry.getValue();
            int i = Mth.floor(entity.getX() / 16.0);
            int j = Mth.floor(entity.getZ() / 16.0);
            if (i == levelChunk.getPos().x && j == levelChunk.getPos().z) {
                levelChunk.addEntity(entity);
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

    public void setKnownState(BlockPos pos, BlockState state) {
        this.setBlock(pos, state, 19);
    }

    /**
     * If on MP, sends a quitting packet.
     */
    @Override
    public void disconnect() {
        this.connection.getConnection().disconnect(new TranslatableComponent("multiplayer.status.quitting"));
    }

    public void animateTick(int posX, int posY, int posZ) {
        int i = 32;
        Random random = new Random();
        boolean bl = false;
        if (this.minecraft.gameMode.getPlayerMode() == GameType.CREATIVE) {
            for (ItemStack itemStack : this.minecraft.player.getHandSlots()) {
                if (itemStack.getItem() == Blocks.BARRIER.asItem()) {
                    bl = true;
                    break;
                }
            }
        }

        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int j = 0; j < 667; j++) {
            this.doAnimateTick(posX, posY, posZ, 16, random, bl, mutableBlockPos);
            this.doAnimateTick(posX, posY, posZ, 32, random, bl, mutableBlockPos);
        }
    }

    public void doAnimateTick(int i, int j, int k, int l, Random random, boolean bl, BlockPos.MutableBlockPos mutableBlockPos) {
        int m = i + this.random.nextInt(l) - this.random.nextInt(l);
        int n = j + this.random.nextInt(l) - this.random.nextInt(l);
        int o = k + this.random.nextInt(l) - this.random.nextInt(l);
        mutableBlockPos.set(m, n, o);
        BlockState blockState = this.getBlockState(mutableBlockPos);
        blockState.getBlock().animateTick(blockState, this, mutableBlockPos, random);
        FluidState fluidState = this.getFluidState(mutableBlockPos);
        if (!fluidState.isEmpty()) {
            fluidState.animateTick(this, mutableBlockPos, random);
            ParticleOptions particleOptions = fluidState.getDripParticle();
            if (particleOptions != null && this.random.nextInt(10) == 0) {
                boolean bl2 = blockState.isFaceSturdy(this, mutableBlockPos, Direction.DOWN);
                BlockPos blockPos = mutableBlockPos.below();
                this.trySpawnDripParticles(blockPos, this.getBlockState(blockPos), particleOptions, bl2);
            }
        }

        if (bl && blockState.is(Blocks.BARRIER)) {
            this.addParticle(ParticleTypes.BARRIER, m + 0.5, n + 0.5, o + 0.5, 0.0, 0.0, 0.0);
        }

        if (!blockState.isCollisionShapeFullBlock(this, mutableBlockPos)) {
            this.getBiome(mutableBlockPos)
                .getAmbientParticle()
                .ifPresent(
                    ambientParticleSettings -> {
                        if (ambientParticleSettings.canSpawn(this.random)) {
                            this.addParticle(
                                ambientParticleSettings.getOptions(),
                                mutableBlockPos.getX() + this.random.nextDouble(),
                                mutableBlockPos.getY() + this.random.nextDouble(),
                                mutableBlockPos.getZ() + this.random.nextDouble(),
                                0.0,
                                0.0,
                                0.0
                            );
                        }
                    }
                );
        }
    }

    private void trySpawnDripParticles(BlockPos blockPos, BlockState blockState, ParticleOptions particleData, boolean shapeDownSolid) {
        if (blockState.getFluidState().isEmpty()) {
            VoxelShape voxelShape = blockState.getCollisionShape(this, blockPos);
            double d = voxelShape.max(Direction.Axis.Y);
            if (d < 1.0) {
                if (shapeDownSolid) {
                    this.spawnFluidParticle(
                        blockPos.getX(), blockPos.getX() + 1, blockPos.getZ(), blockPos.getZ() + 1, blockPos.getY() + 1 - 0.05, particleData
                    );
                }
            } else if (!blockState.is(BlockTags.IMPERMEABLE)) {
                double e = voxelShape.min(Direction.Axis.Y);
                if (e > 0.0) {
                    this.spawnParticle(blockPos, particleData, voxelShape, blockPos.getY() + e - 0.05);
                } else {
                    BlockPos blockPos2 = blockPos.below();
                    BlockState blockState2 = this.getBlockState(blockPos2);
                    VoxelShape voxelShape2 = blockState2.getCollisionShape(this, blockPos2);
                    double f = voxelShape2.max(Direction.Axis.Y);
                    if (f < 1.0 && blockState2.getFluidState().isEmpty()) {
                        this.spawnParticle(blockPos, particleData, voxelShape, blockPos.getY() - 0.05);
                    }
                }
            }
        }
    }

    private void spawnParticle(BlockPos pos, ParticleOptions particleData, VoxelShape voxelShape, double y) {
        this.spawnFluidParticle(
            pos.getX() + voxelShape.min(Direction.Axis.X),
            pos.getX() + voxelShape.max(Direction.Axis.X),
            pos.getZ() + voxelShape.min(Direction.Axis.Z),
            pos.getZ() + voxelShape.max(Direction.Axis.Z),
            y,
            particleData
        );
    }

    private void spawnFluidParticle(double xStart, double xEnd, double zStart, double zEnd, double y, ParticleOptions particleData) {
        this.addParticle(particleData, Mth.lerp(this.random.nextDouble(), xStart, xEnd), y, Mth.lerp(this.random.nextDouble(), zStart, zEnd), 0.0, 0.0, 0.0);
    }

    public void removeAllPendingEntityRemovals() {
        ObjectIterator<Entry<Entity>> objectIterator = this.entitiesById.int2ObjectEntrySet().iterator();

        while (objectIterator.hasNext()) {
            Entry<Entity> entry = objectIterator.next();
            Entity entity = entry.getValue();
            if (entity.removed) {
                objectIterator.remove();
                this.onEntityRemoved(entity);
            }
        }
    }

    /**
     * Adds some basic stats of the world to the given crash report.
     */
    @Override
    public CrashReportCategory fillReportDetails(CrashReport report) {
        CrashReportCategory crashReportCategory = super.fillReportDetails(report);
        crashReportCategory.setDetail("Server brand", () -> this.minecraft.player.getServerBrand());
        crashReportCategory.setDetail(
            "Server type", () -> this.minecraft.getSingleplayerServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server"
        );
        return crashReportCategory;
    }

    @Override
    public void playSound(@Nullable Player player, double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch) {
        if (player == this.minecraft.player) {
            this.playLocalSound(x, y, z, sound, category, volume, pitch, false);
        }
    }

    @Override
    public void playSound(@Nullable Player player, Entity entity, SoundEvent event, SoundSource category, float volume, float pitch) {
        if (player == this.minecraft.player) {
            this.minecraft.getSoundManager().play(new EntityBoundSoundInstance(event, category, entity));
        }
    }

    public void playLocalSound(BlockPos pos, SoundEvent sound, SoundSource category, float volume, float pitch, boolean distanceDelay) {
        this.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, category, volume, pitch, distanceDelay);
    }

    @Override
    public void playLocalSound(double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch, boolean distanceDelay) {
        double d = this.minecraft.gameRenderer.getMainCamera().getPosition().distanceToSqr(x, y, z);
        SimpleSoundInstance simpleSoundInstance = new SimpleSoundInstance(sound, category, volume, pitch, x, y, z);
        if (distanceDelay && d > 100.0) {
            double e = Math.sqrt(d) / 40.0;
            this.minecraft.getSoundManager().playDelayed(simpleSoundInstance, (int)(e * 20.0));
        } else {
            this.minecraft.getSoundManager().play(simpleSoundInstance);
        }
    }

    @Override
    public void createFireworks(double x, double y, double z, double motionX, double motionY, double motionZ, @Nullable CompoundTag compound) {
        this.minecraft.particleEngine.add(new FireworkParticles.Starter(this, x, y, z, motionX, motionY, motionZ, this.minecraft.particleEngine, compound));
    }

    @Override
    public void sendPacketToServer(Packet<?> packet) {
        this.connection.send(packet);
    }

    @Override
    public RecipeManager getRecipeManager() {
        return this.connection.getRecipeManager();
    }

    public void setScoreboard(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    @Override
    public TickList<Block> getBlockTicks() {
        return EmptyTickList.empty();
    }

    @Override
    public TickList<Fluid> getLiquidTicks() {
        return EmptyTickList.empty();
    }

    /**
     * Gets the world's chunk provider
     */
    public ClientChunkCache getChunkSource() {
        return this.chunkSource;
    }

    @Nullable
    @Override
    public MapItemSavedData getMapData(String mapName) {
        return this.mapData.get(mapName);
    }

    @Override
    public void setMapData(MapItemSavedData mapItemSavedData) {
        this.mapData.put(mapItemSavedData.getId(), mapItemSavedData);
    }

    @Override
    public int getFreeMapId() {
        return 0;
    }

    @Override
    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    @Override
    public TagContainer getTagManager() {
        return this.connection.getTags();
    }

    @Override
    public RegistryAccess registryAccess() {
        return this.connection.registryAccess();
    }

    /**
     * Flags are as in setBlockState
     */
    @Override
    public void sendBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags) {
        this.levelRenderer.blockChanged(this, pos, oldState, newState, flags);
    }

    @Override
    public void setBlocksDirty(BlockPos blockPos, BlockState oldState, BlockState newState) {
        this.levelRenderer.setBlockDirty(blockPos, oldState, newState);
    }

    public void setSectionDirtyWithNeighbors(int sectionX, int sectionY, int sectionZ) {
        this.levelRenderer.setSectionDirtyWithNeighbors(sectionX, sectionY, sectionZ);
    }

    @Override
    public void destroyBlockProgress(int breakerId, BlockPos pos, int progress) {
        this.levelRenderer.destroyBlockProgress(breakerId, pos, progress);
    }

    @Override
    public void globalLevelEvent(int id, BlockPos pos, int data) {
        this.levelRenderer.globalLevelEvent(id, pos, data);
    }

    @Override
    public void levelEvent(@Nullable Player player, int type, BlockPos pos, int data) {
        try {
            this.levelRenderer.levelEvent(player, type, pos, data);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Playing level event");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Level event being played");
            crashReportCategory.setDetail("Block coordinates", CrashReportCategory.formatLocation(pos));
            crashReportCategory.setDetail("Event source", player);
            crashReportCategory.setDetail("Event type", type);
            crashReportCategory.setDetail("Event data", data);
            throw new ReportedException(crashReport);
        }
    }

    @Override
    public void addParticle(ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        this.levelRenderer.addParticle(particleData, particleData.getType().getOverrideLimiter(), x, y, z, xSpeed, ySpeed, zSpeed);
    }

    @Override
    public void addParticle(ParticleOptions particleData, boolean forceAlwaysRender, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        this.levelRenderer.addParticle(particleData, particleData.getType().getOverrideLimiter() || forceAlwaysRender, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    @Override
    public void addAlwaysVisibleParticle(ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        this.levelRenderer.addParticle(particleData, false, true, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    @Override
    public void addAlwaysVisibleParticle(
        ParticleOptions particleData, boolean ignoreRange, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
    ) {
        this.levelRenderer.addParticle(particleData, particleData.getType().getOverrideLimiter() || ignoreRange, true, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    @Override
    public List<AbstractClientPlayer> players() {
        return this.players;
    }

    @Override
    public Biome getUncachedNoiseBiome(int x, int y, int z) {
        return this.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).getOrThrow(Biomes.PLAINS);
    }

    public float getSkyDarken(float partialTicks) {
        float f = this.getTimeOfDay(partialTicks);
        float g = 1.0F - (Mth.cos(f * (float) (Math.PI * 2)) * 2.0F + 0.2F);
        g = Mth.clamp(g, 0.0F, 1.0F);
        g = 1.0F - g;
        g = (float)(g * (1.0 - this.getRainLevel(partialTicks) * 5.0F / 16.0));
        g = (float)(g * (1.0 - this.getThunderLevel(partialTicks) * 5.0F / 16.0));
        return g * 0.8F + 0.2F;
    }

    public Vec3 getSkyColor(BlockPos blockPos, float f) {
        float g = this.getTimeOfDay(f);
        float h = Mth.cos(g * (float) (Math.PI * 2)) * 2.0F + 0.5F;
        h = Mth.clamp(h, 0.0F, 1.0F);
        Biome biome = this.getBiome(blockPos);
        int i = biome.getSkyColor();
        float j = (i >> 16 & 0xFF) / 255.0F;
        float k = (i >> 8 & 0xFF) / 255.0F;
        float l = (i & 0xFF) / 255.0F;
        j *= h;
        k *= h;
        l *= h;
        float m = this.getRainLevel(f);
        if (m > 0.0F) {
            float n = (j * 0.3F + k * 0.59F + l * 0.11F) * 0.6F;
            float o = 1.0F - m * 0.75F;
            j = j * o + n * (1.0F - o);
            k = k * o + n * (1.0F - o);
            l = l * o + n * (1.0F - o);
        }

        float p = this.getThunderLevel(f);
        if (p > 0.0F) {
            float q = (j * 0.3F + k * 0.59F + l * 0.11F) * 0.2F;
            float r = 1.0F - p * 0.75F;
            j = j * r + q * (1.0F - r);
            k = k * r + q * (1.0F - r);
            l = l * r + q * (1.0F - r);
        }

        if (this.skyFlashTime > 0) {
            float s = this.skyFlashTime - f;
            if (s > 1.0F) {
                s = 1.0F;
            }

            s *= 0.45F;
            j = j * (1.0F - s) + 0.8F * s;
            k = k * (1.0F - s) + 0.8F * s;
            l = l * (1.0F - s) + 1.0F * s;
        }

        return new Vec3(j, k, l);
    }

    public Vec3 getCloudColor(float partialTicks) {
        float f = this.getTimeOfDay(partialTicks);
        float g = Mth.cos(f * (float) (Math.PI * 2)) * 2.0F + 0.5F;
        g = Mth.clamp(g, 0.0F, 1.0F);
        float h = 1.0F;
        float i = 1.0F;
        float j = 1.0F;
        float k = this.getRainLevel(partialTicks);
        if (k > 0.0F) {
            float l = (h * 0.3F + i * 0.59F + j * 0.11F) * 0.6F;
            float m = 1.0F - k * 0.95F;
            h = h * m + l * (1.0F - m);
            i = i * m + l * (1.0F - m);
            j = j * m + l * (1.0F - m);
        }

        h *= g * 0.9F + 0.1F;
        i *= g * 0.9F + 0.1F;
        j *= g * 0.85F + 0.15F;
        float n = this.getThunderLevel(partialTicks);
        if (n > 0.0F) {
            float o = (h * 0.3F + i * 0.59F + j * 0.11F) * 0.2F;
            float p = 1.0F - n * 0.95F;
            h = h * p + o * (1.0F - p);
            i = i * p + o * (1.0F - p);
            j = j * p + o * (1.0F - p);
        }

        return new Vec3(h, i, j);
    }

    public float getStarBrightness(float partialTicks) {
        float f = this.getTimeOfDay(partialTicks);
        float g = 1.0F - (Mth.cos(f * (float) (Math.PI * 2)) * 2.0F + 0.25F);
        g = Mth.clamp(g, 0.0F, 1.0F);
        return g * g * 0.5F;
    }

    public int getSkyFlashTime() {
        return this.skyFlashTime;
    }

    @Override
    public void setSkyFlashTime(int timeFlash) {
        this.skyFlashTime = timeFlash;
    }

    @Override
    public float getShade(Direction direction, boolean isShade) {
        boolean bl = this.effects().constantAmbientLight();
        if (!isShade) {
            return bl ? 0.9F : 1.0F;
        }

        switch (direction) {
            case DOWN:
                return bl ? 0.9F : 0.5F;
            case UP:
                return bl ? 0.9F : 1.0F;
            case NORTH:
            case SOUTH:
                return 0.8F;
            case WEST:
            case EAST:
                return 0.6F;
            default:
                return 1.0F;
        }
    }

    @Override
    public int getBlockTint(BlockPos blockPos, ColorResolver colorResolver) {
        BlockTintCache blockTintCache = this.tintCaches.get(colorResolver);
        return blockTintCache.getColor(blockPos, () -> this.calculateBlockTint(blockPos, colorResolver));
    }

    public int calculateBlockTint(BlockPos blockPos, ColorResolver colorResolver) {
        int i = Minecraft.getInstance().options.biomeBlendRadius;
        if (i == 0) {
            return colorResolver.getColor(this.getBiome(blockPos), blockPos.getX(), blockPos.getZ());
        }

        int j = (i * 2 + 1) * (i * 2 + 1);
        int k = 0;
        int l = 0;
        int m = 0;
        Cursor3D cursor3D = new Cursor3D(blockPos.getX() - i, blockPos.getY(), blockPos.getZ() - i, blockPos.getX() + i, blockPos.getY(), blockPos.getZ() + i);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        while (cursor3D.advance()) {
            mutableBlockPos.set(cursor3D.nextX(), cursor3D.nextY(), cursor3D.nextZ());
            int n = colorResolver.getColor(this.getBiome(mutableBlockPos), mutableBlockPos.getX(), mutableBlockPos.getZ());
            k += (n & 0xFF0000) >> 16;
            l += (n & 0xFF00) >> 8;
            m += n & 0xFF;
        }

        return (k / j & 0xFF) << 16 | (l / j & 0xFF) << 8 | m / j & 0xFF;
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

    public void setDefaultSpawnPos(BlockPos spawnPos, float f) {
        this.levelData.setSpawn(spawnPos, f);
    }

    @Override
    public String toString() {
        return "ClientLevel";
    }

    /**
     * Returns the world's WorldInfo object
     */
    public ClientLevel.ClientLevelData getLevelData() {
        return this.clientLevelData;
    }

    @Environment(EnvType.CLIENT)
    public static class ClientLevelData implements WritableLevelData {
        private final boolean hardcore;
        private final GameRules gameRules;
        private final boolean isFlat;
        private int xSpawn;
        private int ySpawn;
        private int zSpawn;
        private float spawnAngle;
        private long gameTime;
        private long dayTime;
        private boolean raining;
        private Difficulty difficulty;
        private boolean difficultyLocked;

        public ClientLevelData(Difficulty difficulty, boolean bl, boolean bl2) {
            this.difficulty = difficulty;
            this.hardcore = bl;
            this.isFlat = bl2;
            this.gameRules = new GameRules();
        }

        /**
         * Returns the x spawn position
         */
        @Override
        public int getXSpawn() {
            return this.xSpawn;
        }

        /**
         * Return the Y axis spawning point of the player.
         */
        @Override
        public int getYSpawn() {
            return this.ySpawn;
        }

        /**
         * Returns the z spawn position
         */
        @Override
        public int getZSpawn() {
            return this.zSpawn;
        }

        @Override
        public float getSpawnAngle() {
            return this.spawnAngle;
        }

        @Override
        public long getGameTime() {
            return this.gameTime;
        }

        /**
         * Get current world time
         */
        @Override
        public long getDayTime() {
            return this.dayTime;
        }

        /**
         * Set the x spawn position to the passed in value
         */
        @Override
        public void setXSpawn(int x) {
            this.xSpawn = x;
        }

        /**
         * Sets the y spawn position
         */
        @Override
        public void setYSpawn(int y) {
            this.ySpawn = y;
        }

        /**
         * Set the z spawn position to the passed in value
         */
        @Override
        public void setZSpawn(int z) {
            this.zSpawn = z;
        }

        @Override
        public void setSpawnAngle(float angle) {
            this.spawnAngle = angle;
        }

        public void setGameTime(long time) {
            this.gameTime = time;
        }

        public void setDayTime(long time) {
            this.dayTime = time;
        }

        @Override
        public void setSpawn(BlockPos spawnPoint, float angle) {
            this.xSpawn = spawnPoint.getX();
            this.ySpawn = spawnPoint.getY();
            this.zSpawn = spawnPoint.getZ();
            this.spawnAngle = angle;
        }

        /**
         * Returns true if it is thundering, false otherwise.
         */
        @Override
        public boolean isThundering() {
            return false;
        }

        /**
         * Returns true if it is raining, false otherwise.
         */
        @Override
        public boolean isRaining() {
            return this.raining;
        }

        /**
         * Sets whether it is raining or not.
         */
        @Override
        public void setRaining(boolean isRaining) {
            this.raining = isRaining;
        }

        /**
         * Returns true if hardcore mode is enabled, otherwise false
         */
        @Override
        public boolean isHardcore() {
            return this.hardcore;
        }

        /**
         * Gets the GameRules class Instance.
         */
        @Override
        public GameRules getGameRules() {
            return this.gameRules;
        }

        @Override
        public Difficulty getDifficulty() {
            return this.difficulty;
        }

        @Override
        public boolean isDifficultyLocked() {
            return this.difficultyLocked;
        }

        @Override
        public void fillCrashReportCategory(CrashReportCategory crashReportCategory) {
            WritableLevelData.super.fillCrashReportCategory(crashReportCategory);
        }

        public void setDifficulty(Difficulty difficulty) {
            this.difficulty = difficulty;
        }

        public void setDifficultyLocked(boolean difficultyLocked) {
            this.difficultyLocked = difficultyLocked;
        }

        public double getHorizonHeight() {
            return this.isFlat ? 0.0 : 63.0;
        }

        public double getClearColorScale() {
            return this.isFlat ? 1.0 : 0.03125;
        }
    }
}

