package net.minecraft.client.multiplayer;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagManager;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.global.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.EmptyTickList;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.TickList;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.Scoreboard;

@Environment(EnvType.CLIENT)
public class MultiPlayerLevel extends Level {
    private final List<Entity> globalEntities = Lists.newArrayList();
    private final Int2ObjectMap<Entity> entitiesById = new Int2ObjectOpenHashMap();
    private final ClientPacketListener connection;
    private final LevelRenderer levelRenderer;
    private final Minecraft minecraft = Minecraft.getInstance();
    private final List<AbstractClientPlayer> players = Lists.newArrayList();
    private int delayUntilNextMoodSound;
    private Scoreboard scoreboard;
    private final Map<String, MapItemSavedData> mapData;

    public MultiPlayerLevel(ClientPacketListener clientPacketListener, LevelSettings levelSettings, DimensionType dimensionType, int i, ProfilerFiller profilerFiller, LevelRenderer levelRenderer) {
        super(new LevelData(levelSettings, "MpServer"), dimensionType, (level, dimension) -> {
            return new ClientChunkCache((MultiPlayerLevel)level, i);
        }, profilerFiller, true);
        this.delayUntilNextMoodSound = this.random.nextInt(12000);
        this.scoreboard = new Scoreboard();
        this.mapData = Maps.newHashMap();
        this.connection = clientPacketListener;
        this.levelRenderer = levelRenderer;
        this.setSpawnPos(new BlockPos(8, 64, 8));
        this.updateSkyBrightness();
        this.prepareWeather();
    }

    public void tick(BooleanSupplier booleanSupplier) {
        this.getWorldBorder().tick();
        this.tickTime();
        this.getProfiler().push("blocks");
        this.chunkSource.tick(booleanSupplier);
        this.playMoodSounds();
        this.getProfiler().pop();
    }

    public Iterable<Entity> entitiesForRendering() {
        return Iterables.concat(this.entitiesById.values(), this.globalEntities);
    }

    public void tickEntities() {
        ProfilerFiller profilerFiller = this.getProfiler();
        profilerFiller.push("entities");
        profilerFiller.push("global");

        for(int i = 0; i < this.globalEntities.size(); ++i) {
            Entity entity = (Entity)this.globalEntities.get(i);
            this.guardEntityTick((entityx) -> {
                ++entityx.tickCount;
                entityx.tick();
            }, entity);
            if (entity.removed) {
                this.globalEntities.remove(i--);
            }
        }

        profilerFiller.popPush("regular");
        ObjectIterator<Int2ObjectMap.Entry<Entity>> objectIterator = this.entitiesById.int2ObjectEntrySet().iterator();

        while(objectIterator.hasNext()) {
            Int2ObjectMap.Entry<Entity> entry = (Int2ObjectMap.Entry)objectIterator.next();
            Entity entity2 = (Entity)entry.getValue();
            if (!entity2.isPassenger()) {
                profilerFiller.push("tick");
                if (!entity2.removed) {
                    this.guardEntityTick(this::tickNonPassenger, entity2);
                }

                profilerFiller.pop();
                profilerFiller.push("remove");
                if (entity2.removed) {
                    objectIterator.remove();
                    this.onEntityRemoved(entity2);
                }

                profilerFiller.pop();
            }
        }

        profilerFiller.pop();
        this.tickBlockEntities();
        profilerFiller.pop();
    }

    public void tickNonPassenger(Entity entity) {
        if (entity instanceof Player || this.getChunkSource().isEntityTickingChunk(entity)) {
            entity.xOld = entity.x;
            entity.yOld = entity.y;
            entity.zOld = entity.z;
            entity.yRotO = entity.yRot;
            entity.xRotO = entity.xRot;
            if (entity.inChunk || entity.isSpectator()) {
                ++entity.tickCount;
                this.getProfiler().push(() -> {
                    return Registry.ENTITY_TYPE.getKey(entity.getType()).toString();
                });
                entity.tick();
                this.getProfiler().pop();
            }

            this.updateChunkPos(entity);
            if (entity.inChunk) {
                Iterator var2 = entity.getPassengers().iterator();

                while(var2.hasNext()) {
                    Entity entity2 = (Entity)var2.next();
                    this.tickPassenger(entity, entity2);
                }
            }

        }
    }

    public void tickPassenger(Entity entity, Entity entity2) {
        if (!entity2.removed && entity2.getVehicle() == entity) {
            if (entity2 instanceof Player || this.getChunkSource().isEntityTickingChunk(entity2)) {
                entity2.xOld = entity2.x;
                entity2.yOld = entity2.y;
                entity2.zOld = entity2.z;
                entity2.yRotO = entity2.yRot;
                entity2.xRotO = entity2.xRot;
                if (entity2.inChunk) {
                    ++entity2.tickCount;
                    entity2.rideTick();
                }

                this.updateChunkPos(entity2);
                if (entity2.inChunk) {
                    Iterator var3 = entity2.getPassengers().iterator();

                    while(var3.hasNext()) {
                        Entity entity3 = (Entity)var3.next();
                        this.tickPassenger(entity2, entity3);
                    }
                }

            }
        } else {
            entity2.stopRiding();
        }
    }

    public void updateChunkPos(Entity entity) {
        this.getProfiler().push("chunkCheck");
        int i = Mth.floor(entity.x / 16.0);
        int j = Mth.floor(entity.y / 16.0);
        int k = Mth.floor(entity.z / 16.0);
        if (!entity.inChunk || entity.xChunk != i || entity.yChunk != j || entity.zChunk != k) {
            if (entity.inChunk && this.hasChunk(entity.xChunk, entity.zChunk)) {
                this.getChunk(entity.xChunk, entity.zChunk).removeEntity(entity, entity.yChunk);
            }

            if (!entity.checkAndResetTeleportedFlag() && !this.hasChunk(i, k)) {
                entity.inChunk = false;
            } else {
                this.getChunk(i, k).addEntity(entity);
            }
        }

        this.getProfiler().pop();
    }

    public void unload(LevelChunk levelChunk) {
        this.blockEntitiesToUnload.addAll(levelChunk.getBlockEntities().values());
        this.chunkSource.getLightEngine().enableLightSources(levelChunk.getPos(), false);
    }

    public boolean hasChunk(int i, int j) {
        return true;
    }

    private void playMoodSounds() {
        if (this.minecraft.player != null) {
            if (this.delayUntilNextMoodSound > 0) {
                --this.delayUntilNextMoodSound;
            } else {
                BlockPos blockPos = new BlockPos(this.minecraft.player);
                BlockPos blockPos2 = blockPos.offset(4 * (this.random.nextInt(3) - 1), 4 * (this.random.nextInt(3) - 1), 4 * (this.random.nextInt(3) - 1));
                double d = blockPos.distSqr(blockPos2);
                if (d >= 4.0 && d <= 256.0) {
                    BlockState blockState = this.getBlockState(blockPos2);
                    if (blockState.isAir() && this.getRawBrightness(blockPos2, 0) <= this.random.nextInt(8) && this.getBrightness(LightLayer.SKY, blockPos2) <= 0) {
                        this.playLocalSound((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.5, (double)blockPos2.getZ() + 0.5, SoundEvents.AMBIENT_CAVE, SoundSource.AMBIENT, 0.7F, 0.8F + this.random.nextFloat() * 0.2F, false);
                        this.delayUntilNextMoodSound = this.random.nextInt(12000) + 6000;
                    }
                }

            }
        }
    }

    public int getEntityCount() {
        return this.entitiesById.size();
    }

    public void addLightning(LightningBolt lightningBolt) {
        this.globalEntities.add(lightningBolt);
    }

    public void addPlayer(int i, AbstractClientPlayer abstractClientPlayer) {
        this.addEntity(i, abstractClientPlayer);
        this.players.add(abstractClientPlayer);
    }

    public void putNonPlayerEntity(int i, Entity entity) {
        this.addEntity(i, entity);
    }

    private void addEntity(int i, Entity entity) {
        this.removeEntity(i);
        this.entitiesById.put(i, entity);
        this.getChunkSource().getChunk(Mth.floor(entity.x / 16.0), Mth.floor(entity.z / 16.0), ChunkStatus.FULL, true).addEntity(entity);
    }

    public void removeEntity(int i) {
        Entity entity = (Entity)this.entitiesById.remove(i);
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
        ObjectIterator var2 = this.entitiesById.int2ObjectEntrySet().iterator();

        while(var2.hasNext()) {
            Int2ObjectMap.Entry<Entity> entry = (Int2ObjectMap.Entry)var2.next();
            Entity entity = (Entity)entry.getValue();
            int i = Mth.floor(entity.x / 16.0);
            int j = Mth.floor(entity.z / 16.0);
            if (i == levelChunk.getPos().x && j == levelChunk.getPos().z) {
                levelChunk.addEntity(entity);
            }
        }

    }

    @Nullable
    public Entity getEntity(int i) {
        return (Entity)this.entitiesById.get(i);
    }

    public void setKnownState(BlockPos blockPos, BlockState blockState) {
        this.setBlock(blockPos, blockState, 19);
    }

    public void disconnect() {
        this.connection.getConnection().disconnect(new TranslatableComponent("multiplayer.status.quitting", new Object[0]));
    }

    public void animateTick(int i, int j, int k) {
        int l = true;
        Random random = new Random();
        ItemStack itemStack = this.minecraft.player.getMainHandItem();
        boolean bl = this.minecraft.gameMode.getPlayerMode() == GameType.CREATIVE && !itemStack.isEmpty() && itemStack.getItem() == Blocks.BARRIER.asItem();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for(int m = 0; m < 667; ++m) {
            this.doAnimateTick(i, j, k, 16, random, bl, mutableBlockPos);
            this.doAnimateTick(i, j, k, 32, random, bl, mutableBlockPos);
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

        if (bl && blockState.getBlock() == Blocks.BARRIER) {
            this.addParticle(ParticleTypes.BARRIER, (double)((float)m + 0.5F), (double)((float)n + 0.5F), (double)((float)o + 0.5F), 0.0, 0.0, 0.0);
        }

    }

    private void trySpawnDripParticles(BlockPos blockPos, BlockState blockState, ParticleOptions particleOptions, boolean bl) {
        if (blockState.getFluidState().isEmpty()) {
            VoxelShape voxelShape = blockState.getCollisionShape(this, blockPos);
            double d = voxelShape.max(Direction.Axis.Y);
            if (d < 1.0) {
                if (bl) {
                    this.spawnFluidParticle((double)blockPos.getX(), (double)(blockPos.getX() + 1), (double)blockPos.getZ(), (double)(blockPos.getZ() + 1), (double)(blockPos.getY() + 1) - 0.05, particleOptions);
                }
            } else if (!blockState.is(BlockTags.IMPERMEABLE)) {
                double e = voxelShape.min(Direction.Axis.Y);
                if (e > 0.0) {
                    this.spawnParticle(blockPos, particleOptions, voxelShape, (double)blockPos.getY() + e - 0.05);
                } else {
                    BlockPos blockPos2 = blockPos.below();
                    BlockState blockState2 = this.getBlockState(blockPos2);
                    VoxelShape voxelShape2 = blockState2.getCollisionShape(this, blockPos2);
                    double f = voxelShape2.max(Direction.Axis.Y);
                    if (f < 1.0 && blockState2.getFluidState().isEmpty()) {
                        this.spawnParticle(blockPos, particleOptions, voxelShape, (double)blockPos.getY() - 0.05);
                    }
                }
            }

        }
    }

    private void spawnParticle(BlockPos blockPos, ParticleOptions particleOptions, VoxelShape voxelShape, double d) {
        this.spawnFluidParticle((double)blockPos.getX() + voxelShape.min(Direction.Axis.X), (double)blockPos.getX() + voxelShape.max(Direction.Axis.X), (double)blockPos.getZ() + voxelShape.min(Direction.Axis.Z), (double)blockPos.getZ() + voxelShape.max(Direction.Axis.Z), d, particleOptions);
    }

    private void spawnFluidParticle(double d, double e, double f, double g, double h, ParticleOptions particleOptions) {
        this.addParticle(particleOptions, Mth.lerp(this.random.nextDouble(), d, e), h, Mth.lerp(this.random.nextDouble(), f, g), 0.0, 0.0, 0.0);
    }

    public void removeAllPendingEntityRemovals() {
        ObjectIterator<Int2ObjectMap.Entry<Entity>> objectIterator = this.entitiesById.int2ObjectEntrySet().iterator();

        while(objectIterator.hasNext()) {
            Int2ObjectMap.Entry<Entity> entry = (Int2ObjectMap.Entry)objectIterator.next();
            Entity entity = (Entity)entry.getValue();
            if (entity.removed) {
                objectIterator.remove();
                this.onEntityRemoved(entity);
            }
        }

    }

    public CrashReportCategory fillReportDetails(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = super.fillReportDetails(crashReport);
        crashReportCategory.setDetail("Server brand", () -> {
            return this.minecraft.player.getServerBrand();
        });
        crashReportCategory.setDetail("Server type", () -> {
            return this.minecraft.getSingleplayerServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server";
        });
        return crashReportCategory;
    }

    public void playSound(@Nullable Player player, double d, double e, double f, SoundEvent soundEvent, SoundSource soundSource, float g, float h) {
        if (player == this.minecraft.player) {
            this.playLocalSound(d, e, f, soundEvent, soundSource, g, h, false);
        }

    }

    public void playSound(@Nullable Player player, Entity entity, SoundEvent soundEvent, SoundSource soundSource, float f, float g) {
        if (player == this.minecraft.player) {
            this.minecraft.getSoundManager().play(new EntityBoundSoundInstance(soundEvent, soundSource, entity));
        }

    }

    public void playLocalSound(BlockPos blockPos, SoundEvent soundEvent, SoundSource soundSource, float f, float g, boolean bl) {
        this.playLocalSound((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, soundEvent, soundSource, f, g, bl);
    }

    public void playLocalSound(double d, double e, double f, SoundEvent soundEvent, SoundSource soundSource, float g, float h, boolean bl) {
        double i = this.minecraft.gameRenderer.getMainCamera().getPosition().distanceToSqr(d, e, f);
        SimpleSoundInstance simpleSoundInstance = new SimpleSoundInstance(soundEvent, soundSource, g, h, (float)d, (float)e, (float)f);
        if (bl && i > 100.0) {
            double j = Math.sqrt(i) / 40.0;
            this.minecraft.getSoundManager().playDelayed(simpleSoundInstance, (int)(j * 20.0));
        } else {
            this.minecraft.getSoundManager().play(simpleSoundInstance);
        }

    }

    public void createFireworks(double d, double e, double f, double g, double h, double i, @Nullable CompoundTag compoundTag) {
        this.minecraft.particleEngine.add(new FireworkParticles.Starter(this, d, e, f, g, h, i, this.minecraft.particleEngine, compoundTag));
    }

    public void sendPacketToServer(Packet<?> packet) {
        this.connection.send(packet);
    }

    public RecipeManager getRecipeManager() {
        return this.connection.getRecipeManager();
    }

    public void setScoreboard(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    public void setDayTime(long l) {
        if (l < 0L) {
            l = -l;
            ((GameRules.BooleanValue)this.getGameRules().getRule(GameRules.RULE_DAYLIGHT)).set(false, (MinecraftServer)null);
        } else {
            ((GameRules.BooleanValue)this.getGameRules().getRule(GameRules.RULE_DAYLIGHT)).set(true, (MinecraftServer)null);
        }

        super.setDayTime(l);
    }

    public TickList<Block> getBlockTicks() {
        return EmptyTickList.empty();
    }

    public TickList<Fluid> getLiquidTicks() {
        return EmptyTickList.empty();
    }

    public ClientChunkCache getChunkSource() {
        return (ClientChunkCache)super.getChunkSource();
    }

    @Nullable
    public MapItemSavedData getMapData(String string) {
        return (MapItemSavedData)this.mapData.get(string);
    }

    public void setMapData(MapItemSavedData mapItemSavedData) {
        this.mapData.put(mapItemSavedData.getId(), mapItemSavedData);
    }

    public int getFreeMapId() {
        return 0;
    }

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    public TagManager getTagManager() {
        return this.connection.getTags();
    }

    public void sendBlockUpdated(BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        this.levelRenderer.blockChanged(this, blockPos, blockState, blockState2, i);
    }

    public void setBlocksDirty(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        this.levelRenderer.setBlockDirty(blockPos, blockState, blockState2);
    }

    public void setSectionDirtyWithNeighbors(int i, int j, int k) {
        this.levelRenderer.setSectionDirtyWithNeighbors(i, j, k);
    }

    public void destroyBlockProgress(int i, BlockPos blockPos, int j) {
        this.levelRenderer.destroyBlockProgress(i, blockPos, j);
    }

    public void globalLevelEvent(int i, BlockPos blockPos, int j) {
        this.levelRenderer.globalLevelEvent(i, blockPos, j);
    }

    public void levelEvent(@Nullable Player player, int i, BlockPos blockPos, int j) {
        try {
            this.levelRenderer.levelEvent(player, i, blockPos, j);
        } catch (Throwable var8) {
            CrashReport crashReport = CrashReport.forThrowable(var8, "Playing level event");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Level event being played");
            crashReportCategory.setDetail("Block coordinates", (Object)CrashReportCategory.formatLocation(blockPos));
            crashReportCategory.setDetail("Event source", (Object)player);
            crashReportCategory.setDetail("Event type", (Object)i);
            crashReportCategory.setDetail("Event data", (Object)j);
            throw new ReportedException(crashReport);
        }
    }

    public void addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
        this.levelRenderer.addParticle(particleOptions, particleOptions.getType().getOverrideLimiter(), d, e, f, g, h, i);
    }

    public void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
        this.levelRenderer.addParticle(particleOptions, particleOptions.getType().getOverrideLimiter() || bl, d, e, f, g, h, i);
    }

    public void addAlwaysVisibleParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
        this.levelRenderer.addParticle(particleOptions, false, true, d, e, f, g, h, i);
    }

    public void addAlwaysVisibleParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
        this.levelRenderer.addParticle(particleOptions, particleOptions.getType().getOverrideLimiter() || bl, true, d, e, f, g, h, i);
    }

    public List<AbstractClientPlayer> players() {
        return this.players;
    }

    public Biome getUncachedNoiseBiome(int i, int j, int k) {
        return Biomes.PLAINS;
    }
}

