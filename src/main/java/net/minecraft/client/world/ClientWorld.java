package net.minecraft.client.world;

import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FaceShape;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.particle.FireworksParticles;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.sound.instance.EmptyMinecartSoundInstance;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.world.chunk.ClientChunkCache;
import net.minecraft.client.world.storage.ClientSavedDataStorage;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.TagManager;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.EmptyWorldStorage;
import net.minecraft.world.tick.EmptyTickList;
import net.minecraft.world.tick.TickList;

@Environment(EnvType.CLIENT)
public class ClientWorld extends World {
    private final ClientPlayNetworkHandler networkHandler;
    private ClientChunkCache chunkCache;
    private final Set<Entity> forcedEntities = Sets.newHashSet();
    private final Set<Entity> pendingEntities = Sets.newHashSet();
    private final Minecraft minecraft = Minecraft.getInstance();
    private final Set<ChunkPos> lastTickingChunks = Sets.newHashSet();
    private int ambientSoundDelay = this.random.nextInt(12000);
    protected Set<ChunkPos> tickingChunks = Sets.newHashSet();
    private Scoreboard scoreboard = new Scoreboard();

    public ClientWorld(
        ClientPlayNetworkHandler clientPlayNetworkHandler, WorldSettings worldSettings, DimensionType dimensionType, Difficulty difficulty, Profiler profiler
    ) {
        super(new EmptyWorldStorage(), new ClientSavedDataStorage(), new WorldData(worldSettings, "MpServer"), dimensionType.create(), profiler, true);
        this.networkHandler = clientPlayNetworkHandler;
        this.getData().setDifficulty(difficulty);
        this.setSpawnPoint(new BlockPos(8, 64, 8));
        this.dimension.init(this);
        this.chunkSource = this.createChunkCache();
        this.initAmbientDarkness();
        this.initWeather();
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
        super.tick(booleanSupplier);
        this.setTime(this.getTime() + 1L);
        if (this.getGameRules().getBoolean("doDaylightCycle")) {
            this.setTimeOfDay(this.getTimeOfDay() + 1L);
        }

        this.profiler.push("reEntryProcessing");

        for (int i = 0; i < 10 && !this.pendingEntities.isEmpty(); i++) {
            Entity entity = this.pendingEntities.iterator().next();
            this.pendingEntities.remove(entity);
            if (!this.entities.contains(entity)) {
                this.addEntity(entity);
            }
        }

        this.profiler.swap("chunkCache");
        this.chunkCache.tick(booleanSupplier);
        this.profiler.swap("blocks");
        this.tickChunks();
        this.profiler.pop();
    }

    @Override
    protected ChunkSource createChunkCache() {
        this.chunkCache = new ClientChunkCache(this);
        return this.chunkCache;
    }

    @Override
    public boolean isChunkLoaded(int i, int j, boolean bl) {
        return bl || this.getChunkSource().getChunk(i, j, true, false) != null;
    }

    protected void purgeTickingChunks() {
        this.tickingChunks.clear();
        int i = this.minecraft.options.viewDistance;
        this.profiler.push("buildList");
        int j = MathHelper.floor(this.minecraft.player.x / 16.0);
        int k = MathHelper.floor(this.minecraft.player.z / 16.0);

        for (int l = -i; l <= i; l++) {
            for (int m = -i; m <= i; m++) {
                this.tickingChunks.add(new ChunkPos(l + j, m + k));
            }
        }

        this.profiler.pop();
    }

    @Override
    protected void tickChunks() {
        this.purgeTickingChunks();
        if (this.ambientSoundDelay > 0) {
            this.ambientSoundDelay--;
        }

        this.lastTickingChunks.retainAll(this.tickingChunks);
        if (this.lastTickingChunks.size() == this.tickingChunks.size()) {
            this.lastTickingChunks.clear();
        }

        int i = 0;

        for (ChunkPos chunkPos : this.tickingChunks) {
            if (!this.lastTickingChunks.contains(chunkPos)) {
                int j = chunkPos.x * 16;
                int k = chunkPos.z * 16;
                this.profiler.push("getChunk");
                WorldChunk worldChunk = this.getChunkAt(chunkPos.x, chunkPos.z);
                this.tickAmbienceAndLight(j, k, worldChunk);
                this.profiler.pop();
                this.lastTickingChunks.add(chunkPos);
                if (++i >= 10) {
                    return;
                }
            }
        }
    }

    @Override
    public boolean addEntity(Entity entity) {
        boolean bl = super.addEntity(entity);
        this.forcedEntities.add(entity);
        if (bl) {
            if (entity instanceof MinecartEntity) {
                this.minecraft.getSoundManager().play(new EmptyMinecartSoundInstance((MinecartEntity)entity));
            }
        } else {
            this.pendingEntities.add(entity);
        }

        return bl;
    }

    @Override
    public void removeEntity(Entity entity) {
        super.removeEntity(entity);
        this.forcedEntities.remove(entity);
    }

    @Override
    protected void notifyEntityAdded(Entity entity) {
        super.notifyEntityAdded(entity);
        if (this.pendingEntities.contains(entity)) {
            this.pendingEntities.remove(entity);
        }
    }

    @Override
    protected void notifyEntityRemoved(Entity entity) {
        super.notifyEntityRemoved(entity);
        if (this.forcedEntities.contains(entity)) {
            if (entity.isAlive()) {
                this.pendingEntities.add(entity);
            } else {
                this.forcedEntities.remove(entity);
            }
        }
    }

    public void forceEntity(int i, Entity entity) {
        Entity entity2 = this.getEntity(i);
        if (entity2 != null) {
            this.removeEntity(entity2);
        }

        this.forcedEntities.add(entity);
        entity.setNetworkId(i);
        if (!this.addEntity(entity)) {
            this.pendingEntities.add(entity);
        }

        this.entitiesByNetworkId.put(i, entity);
    }

    @Nullable
    @Override
    public Entity getEntity(int i) {
        return i == this.minecraft.player.getNetworkId() ? this.minecraft.player : super.getEntity(i);
    }

    public Entity removeEntity(int i) {
        Entity entity = this.entitiesByNetworkId.remove(i);
        if (entity != null) {
            this.forcedEntities.remove(entity);
            this.removeEntity(entity);
        }

        return entity;
    }

    public void setBlockStateFromPacket(BlockPos blockPos, BlockState blockState) {
        this.setBlockState(blockPos, blockState, 19);
    }

    @Override
    public void disconnect() {
        this.networkHandler.getConnection().disconnect(new TranslatableText("multiplayer.status.quitting"));
    }

    @Override
    protected void tickWeather() {
    }

    @Override
    protected void tickAmbienceAndLight(int i, int j, WorldChunk worldChunk) {
        super.tickAmbienceAndLight(i, j, worldChunk);
        if (this.ambientSoundDelay == 0) {
            this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
            int k = this.randomTickLCG >> 2;
            int l = k & 15;
            int m = k >> 8 & 15;
            int n = k >> 16 & 0xFF;
            BlockPos blockPos = new BlockPos(l + i, n, m + j);
            BlockState blockState = worldChunk.getBlockState(blockPos);
            l += i;
            m += j;
            if (blockState.isAir() && this.getLight(blockPos, 0) <= this.random.nextInt(8) && this.getLight(LightType.SKY, blockPos) <= 0) {
                double d = this.minecraft.player.squaredDistanceTo(l + 0.5, n + 0.5, m + 0.5);
                if (this.minecraft.player != null && d > 4.0 && d < 256.0) {
                    this.playSound(
                        l + 0.5, n + 0.5, m + 0.5, SoundEvents.AMBIENT_CAVE, SoundCategory.AMBIENT, 0.7F, 0.8F + this.random.nextFloat() * 0.2F, false
                    );
                    this.ambientSoundDelay = this.random.nextInt(12000) + 6000;
                }
            }
        }
    }

    public void doRandomDisplayTicks(int i, int j, int k) {
        int l = 32;
        Random random = new Random();
        ItemStack itemStack = this.minecraft.player.getItemInMainHand();
        boolean bl = this.minecraft.interactionManager.getGameMode() == GameMode.CREATIVE
            && !itemStack.isEmpty()
            && itemStack.getItem() == Blocks.BARRIER.asItem();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int m = 0; m < 667; m++) {
            this.doRandomDisplayTick(i, j, k, 16, random, bl, mutable);
            this.doRandomDisplayTick(i, j, k, 32, random, bl, mutable);
        }
    }

    public void doRandomDisplayTick(int i, int j, int k, int l, Random random, boolean bl, BlockPos.Mutable mutable) {
        int m = i + this.random.nextInt(l) - this.random.nextInt(l);
        int n = j + this.random.nextInt(l) - this.random.nextInt(l);
        int o = k + this.random.nextInt(l) - this.random.nextInt(l);
        mutable.set(m, n, o);
        BlockState blockState = this.getBlockState(mutable);
        blockState.getBlock().randomDisplayTick(blockState, this, mutable, random);
        FluidState fluidState = this.getFluidState(mutable);
        if (!fluidState.isEmpty()) {
            fluidState.randomDisplayTick(this, mutable, random);
            ParticleOptions particleOptions = fluidState.getDripParticle();
            if (particleOptions != null && this.random.nextInt(10) == 0) {
                boolean bl2 = blockState.getFaceShape(this, mutable, Direction.DOWN) == FaceShape.SOLID;
                BlockPos blockPos = mutable.down();
                this.addDripParticles(blockPos, this.getBlockState(blockPos), particleOptions, bl2);
            }
        }

        if (bl && blockState.getBlock() == Blocks.BARRIER) {
            this.addParticle(ParticleTypes.BARRIER, m + 0.5F, n + 0.5F, o + 0.5F, 0.0, 0.0, 0.0);
        }
    }

    private void addDripParticles(BlockPos blockPos, BlockState blockState, ParticleOptions particleOptions, boolean bl) {
        if (blockState.getFluidState().isEmpty()) {
            VoxelShape voxelShape = blockState.getCollisionShape(this, blockPos);
            double d = voxelShape.max(Direction.Axis.Y);
            if (d < 1.0) {
                if (bl) {
                    this.addDripParticle(
                        blockPos.getX(), blockPos.getX() + 1, blockPos.getZ(), blockPos.getZ() + 1, blockPos.getY() + 1 - 0.05, particleOptions
                    );
                }
            } else if (!blockState.is(BlockTags.IMPERMEABLE)) {
                double e = voxelShape.min(Direction.Axis.Y);
                if (e > 0.0) {
                    this.addDripParticle(blockPos, particleOptions, voxelShape, blockPos.getY() + e - 0.05);
                } else {
                    BlockPos blockPos2 = blockPos.down();
                    BlockState blockState2 = this.getBlockState(blockPos2);
                    VoxelShape voxelShape2 = blockState2.getCollisionShape(this, blockPos2);
                    double f = voxelShape2.max(Direction.Axis.Y);
                    if (f < 1.0 && blockState2.getFluidState().isEmpty()) {
                        this.addDripParticle(blockPos, particleOptions, voxelShape, blockPos.getY() - 0.05);
                    }
                }
            }
        }
    }

    private void addDripParticle(BlockPos blockPos, ParticleOptions particleOptions, VoxelShape voxelShape, double d) {
        this.addDripParticle(
            blockPos.getX() + voxelShape.min(Direction.Axis.X),
            blockPos.getX() + voxelShape.max(Direction.Axis.X),
            blockPos.getZ() + voxelShape.min(Direction.Axis.Z),
            blockPos.getZ() + voxelShape.max(Direction.Axis.Z),
            d,
            particleOptions
        );
    }

    private void addDripParticle(double d, double e, double f, double g, double h, ParticleOptions particleOptions) {
        this.addParticle(particleOptions, d + (e - d) * this.random.nextDouble(), h, f + (g - f) * this.random.nextDouble(), 0.0, 0.0, 0.0);
    }

    public void unloadEntities() {
        this.entities.removeAll(this.entitiesToRemove);

        for (int i = 0; i < this.entitiesToRemove.size(); i++) {
            Entity entity = this.entitiesToRemove.get(i);
            int j = entity.chunkX;
            int k = entity.chunkZ;
            if (entity.inChunk && this.isChunkLoaded(j, k, true)) {
                this.getChunkAt(j, k).removeEntity(entity);
            }
        }

        for (int l = 0; l < this.entitiesToRemove.size(); l++) {
            this.notifyEntityRemoved(this.entitiesToRemove.get(l));
        }

        this.entitiesToRemove.clear();

        for (int m = 0; m < this.entities.size(); m++) {
            Entity entity2 = this.entities.get(m);
            Entity entity3 = entity2.getMount();
            if (entity3 != null) {
                if (!entity3.removed && entity3.hasPassenger(entity2)) {
                    continue;
                }

                entity2.stopRiding();
            }

            if (entity2.removed) {
                int n = entity2.chunkX;
                int o = entity2.chunkZ;
                if (entity2.inChunk && this.isChunkLoaded(n, o, true)) {
                    this.getChunkAt(n, o).removeEntity(entity2);
                }

                this.entities.remove(m--);
                this.notifyEntityRemoved(entity2);
            }
        }
    }

    @Override
    public CrashReportCategory populateCrashReport(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = super.populateCrashReport(crashReport);
        crashReportCategory.add("Forced entities", () -> this.forcedEntities.size() + " total; " + this.forcedEntities);
        crashReportCategory.add("Retry entities", () -> this.pendingEntities.size() + " total; " + this.pendingEntities);
        crashReportCategory.add("Server brand", () -> this.minecraft.player.getServerBrand());
        crashReportCategory.add(
            "Server type", () -> this.minecraft.getServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server"
        );
        return crashReportCategory;
    }

    @Override
    public void playSound(
        @Nullable PlayerEntity playerEntity, double d, double e, double f, SoundEvent soundEvent, SoundCategory soundCategory, float g, float h
    ) {
        if (playerEntity == this.minecraft.player) {
            this.playSound(d, e, f, soundEvent, soundCategory, g, h, false);
        }
    }

    public void playSound(BlockPos blockPos, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g, boolean bl) {
        this.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, soundEvent, soundCategory, f, g, bl);
    }

    @Override
    public void playSound(double d, double e, double f, SoundEvent soundEvent, SoundCategory soundCategory, float g, float h, boolean bl) {
        double i = this.minecraft.getCamera().squaredDistanceTo(d, e, f);
        SimpleSoundInstance simpleSoundInstance = new SimpleSoundInstance(soundEvent, soundCategory, g, h, (float)d, (float)e, (float)f);
        if (bl && i > 100.0) {
            double j = Math.sqrt(i) / 40.0;
            this.minecraft.getSoundManager().play(simpleSoundInstance, (int)(j * 20.0));
        } else {
            this.minecraft.getSoundManager().play(simpleSoundInstance);
        }
    }

    @Override
    public void addFireworksParticle(double d, double e, double f, double g, double h, double i, @Nullable NbtCompound nbtCompound) {
        this.minecraft.particleManager.add(new FireworksParticles.Starter(this, d, e, f, g, h, i, this.minecraft.particleManager, nbtCompound));
    }

    @Override
    public void sendPacketToServer(Packet<?> packet) {
        this.networkHandler.sendPacket(packet);
    }

    @Override
    public CraftingManager getCraftingManager() {
        return this.networkHandler.getCraftingManager();
    }

    public void setScoreboard(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    @Override
    public void setTimeOfDay(long l) {
        if (l < 0L) {
            l = -l;
            this.getGameRules().set("doDaylightCycle", "false", null);
        } else {
            this.getGameRules().set("doDaylightCycle", "true", null);
        }

        super.setTimeOfDay(l);
    }

    @Override
    public TickList<Block> getBlockTicks() {
        return EmptyTickList.getInstance();
    }

    @Override
    public TickList<Fluid> getFluidTicks() {
        return EmptyTickList.getInstance();
    }

    public ClientChunkCache getChunkSource() {
        return (ClientChunkCache)super.getChunkSource();
    }

    @Override
    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    @Override
    public TagManager getTagManager() {
        return this.networkHandler.getTags();
    }
}

