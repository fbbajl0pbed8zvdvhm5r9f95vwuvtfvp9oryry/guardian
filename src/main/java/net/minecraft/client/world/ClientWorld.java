package net.minecraft.client.world;

import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2553;
import net.minecraft.class_4761;
import net.minecraft.class_4762;
import net.minecraft.class_4763;
import net.minecraft.class_4764;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1341;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.sound.MinecartMovingSoundInstance;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.EmptySaveHandler;
import net.minecraft.world.GameMode;
import net.minecraft.world.TemporaryStateManager;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkProvider;
import net.minecraft.world.chunk.ClientChunkProvider;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;

@Environment(EnvType.CLIENT)
public class ClientWorld extends World {
    private ClientPlayNetworkHandler clientNetHandler;
    private ClientChunkProvider clientChunkCache;
    private final Set world = Sets.newHashSet();
    private final Set entitiesForSpawn = Sets.newHashSet();
    private final MinecraftClient client = MinecraftClient.getInstance();
    private final Set previousChunkPos = Sets.newHashSet();

    public ClientWorld(ClientPlayNetworkHandler var1, LevelInfo var2, int var3, Difficulty var4, Profiler var5) {
        super(new EmptySaveHandler(), new LevelProperties(var2, "MpServer"), Dimension.getById(var3), var5, true);
        this.clientNetHandler = var1;
        this.getLevelProperties().setDifficulty(var4);
        this.setSpawnPos(new BlockPos(8, 64, 8));
        this.dimension.copyFromWorld(this);
        this.chunkProvider = this.getChunkCache();
        this.persistentStateManager = new TemporaryStateManager();
        this.calculateAmbientDarkness();
        this.initWeatherGradients();
    }

    @Override
    public void tick() {
        super.tick();
        this.setTime(this.getLastUpdateTime() + 1L);
        if (this.getGameRules().getBoolean("doDaylightCycle")) {
            this.setTimeOfDay(this.getTimeOfDay() + 1L);
        }

        this.profiler.push("reEntryProcessing");

        for (int var1 = 0; var1 < 10 && !this.entitiesForSpawn.isEmpty(); var1++) {
            Entity var2 = (Entity)this.entitiesForSpawn.iterator().next();
            this.entitiesForSpawn.remove(var2);
            if (!this.loadedEntities.contains(var2)) {
                this.spawnEntity(var2);
            }
        }

        this.profiler.swap("chunkCache");
        this.clientChunkCache.tickChunks();
        this.profiler.swap("blocks");
        this.tickBlocks();
        this.profiler.pop();
    }

    public void method_1251(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    @Override
    protected ChunkProvider getChunkCache() {
        this.clientChunkCache = new ClientChunkProvider(this);
        return this.clientChunkCache;
    }

    @Override
    protected void tickBlocks() {
        super.tickBlocks();
        this.previousChunkPos.retainAll(this.field_4530);
        if (this.previousChunkPos.size() == this.field_4530.size()) {
            this.previousChunkPos.clear();
        }

        int var1 = 0;

        for (ChunkPos var3 : this.field_4530) {
            if (!this.previousChunkPos.contains(var3)) {
                int var4 = var3.x * 16;
                int var5 = var3.z * 16;
                this.profiler.push("getChunk");
                Chunk var6 = this.getChunk(var3.x, var3.z);
                this.method_3605(var4, var5, var6);
                this.profiler.pop();
                this.previousChunkPos.add(var3);
                if (++var1 >= 10) {
                    return;
                }
            }
        }
    }

    public void handleChunk(int var1, int var2, boolean var3) {
        if (var3) {
            this.clientChunkCache.getOrGenerateChunk(var1, var2);
        } else {
            this.clientChunkCache.unloadChunk(var1, var2);
        }

        if (!var3) {
            this.onRenderRegionUpdate(var1 * 16, 0, var2 * 16, var1 * 16 + 15, 256, var2 * 16 + 15);
        }
    }

    @Override
    public boolean spawnEntity(Entity var1) {
        boolean var2 = super.spawnEntity(var1);
        this.world.add(var1);
        if (!var2) {
            this.entitiesForSpawn.add(var1);
        } else if (var1 instanceof AbstractMinecartEntity) {
            this.client.getSoundManager().play(new MinecartMovingSoundInstance((AbstractMinecartEntity)var1));
        }

        return var2;
    }

    @Override
    public void removeEntity(Entity var1) {
        super.removeEntity(var1);
        this.world.remove(var1);
    }

    @Override
    protected void onEntitySpawned(Entity var1) {
        super.onEntitySpawned(var1);
        if (this.entitiesForSpawn.contains(var1)) {
            this.entitiesForSpawn.remove(var1);
        }
    }

    @Override
    protected void onEntityRemoved(Entity var1) {
        super.onEntityRemoved(var1);
        boolean var2 = false;
        if (this.world.contains(var1)) {
            if (var1.isAlive()) {
                this.entitiesForSpawn.add(var1);
                var2 = true;
            } else {
                this.world.remove(var1);
            }
        }
    }

    public void addEntity(int var1, Entity var2) {
        Entity var3 = this.getEntityById(var1);
        if (var3 != null) {
            this.removeEntity(var3);
        }

        this.world.add(var2);
        var2.setEntityId(var1);
        if (!this.spawnEntity(var2)) {
            this.entitiesForSpawn.add(var2);
        }

        this.idToEntity.set(var1, var2);
    }

    @Override
    public Entity getEntityById(int var1) {
        return var1 == this.client.player.getEntityId() ? this.client.player : super.getEntityById(var1);
    }

    public Entity removeEntity(int var1) {
        Entity var2 = (Entity)this.idToEntity.remove(var1);
        if (var2 != null) {
            this.world.remove(var2);
            this.removeEntity(var2);
        }

        return var2;
    }

    public boolean setBlockStateWithoutNeighborUpdates(BlockPos var1, BlockState var2) {
        int var3 = var1.getX();
        int var4 = var1.getY();
        int var5 = var1.getZ();
        this.method_1251(var3, var4, var5, var3, var4, var5);
        return super.setBlockState(var1, var2, 3);
    }

    @Override
    public void disconnect() {
        this.clientNetHandler.getClientConnection().disconnect(new LiteralText("Quitting"));
    }

    @Override
    protected void tickWeather() {
    }

    @Override
    protected int getNextMapId() {
        return this.client.options.viewDistance;
    }

    public void spawnRandomParticles(int var1, int var2, int var3) {
        byte var4 = 16;
        Random var5 = new Random();
        ItemStack var6 = this.client.player.getStackInHand();
        boolean var7 = this.client.interactionManager.method_9667() == GameMode.CREATIVE
            && var6 != null
            && Block.getBlockFromItem(var6.getItem()) == Blocks.BARRIER;
        class_2553 var8 = new class_2553();

        for (int var9 = 0; var9 < 1000; var9++) {
            int var10 = var1 + this.random.nextInt(var4) - this.random.nextInt(var4);
            int var11 = var2 + this.random.nextInt(var4) - this.random.nextInt(var4);
            int var12 = var3 + this.random.nextInt(var4) - this.random.nextInt(var4);
            var8.method_10512(var10, var11, var12);
            BlockState var13 = this.getBlockState(var8);
            var13.getBlock().randomDisplayTick(this, var8, var13, var5);
            if (var7 && var13.getBlock() == Blocks.BARRIER) {
                this.addParticle(ParticleType.BARRIER, var10 + 0.5F, var11 + 0.5F, var12 + 0.5F, 0.0, 0.0, 0.0);
            }
        }
    }

    public void clearEntities() {
        this.loadedEntities.removeAll(this.unloadedEntities);

        for (int var1 = 0; var1 < this.unloadedEntities.size(); var1++) {
            Entity var2 = (Entity)this.unloadedEntities.get(var1);
            int var3 = var2.chunkX;
            int var4 = var2.chunkZ;
            if (var2.updateNeeded && this.isChunkLoaded(var3, var4, true)) {
                this.getChunk(var3, var4).removeEntity(var2);
            }
        }

        for (int var5 = 0; var5 < this.unloadedEntities.size(); var5++) {
            this.onEntityRemoved((Entity)this.unloadedEntities.get(var5));
        }

        this.unloadedEntities.clear();

        for (int var6 = 0; var6 < this.loadedEntities.size(); var6++) {
            Entity var7 = (Entity)this.loadedEntities.get(var6);
            if (var7.vehicle != null) {
                if (!var7.vehicle.removed && var7.vehicle.rider == var7) {
                    continue;
                }

                var7.vehicle.rider = null;
                var7.vehicle = null;
            }

            if (var7.removed) {
                int var8 = var7.chunkX;
                int var9 = var7.chunkZ;
                if (var7.updateNeeded && this.isChunkLoaded(var8, var9, true)) {
                    this.getChunk(var8, var9).removeEntity(var7);
                }

                this.loadedEntities.remove(var6--);
                this.onEntityRemoved(var7);
            }
        }
    }

    @Override
    public CrashReportSection addToCrashReport(CrashReport var1) {
        CrashReportSection var2 = super.addToCrashReport(var1);
        var2.add("Forced entities", new class_4761(this));
        var2.add("Retry entities", new class_4762(this));
        var2.add("Server brand", new class_4763(this));
        var2.add("Server type", new class_4764(this));
        return var2;
    }

    public void playSound(BlockPos var1, String var2, float var3, float var4, boolean var5) {
        this.playSound(var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5, var2, var3, var4, var5);
    }

    @Override
    public void playSound(double var1, double var3, double var5, String var7, float var8, float var9, boolean var10) {
        double var11 = this.client.getCameraEntity().squaredDistanceTo(var1, var3, var5);
        PositionedSoundInstance var13 = new PositionedSoundInstance(new Identifier(var7), var8, var9, (float)var1, (float)var3, (float)var5);
        if (var10 && var11 > 100.0) {
            double var14 = Math.sqrt(var11) / 40.0;
            this.client.getSoundManager().play(var13, (int)(var14 * 20.0));
        } else {
            this.client.getSoundManager().play(var13);
        }
    }

    @Override
    public void addFireworkParticle(double var1, double var3, double var5, double var7, double var9, double var11, NbtCompound var13) {
        this.client.particleManager.addParticle(new class_1341(this, var1, var3, var5, var7, var9, var11, this.client.particleManager, var13));
    }

    public void setScoreboard(Scoreboard var1) {
        this.scoreboard = var1;
    }

    @Override
    public void setTimeOfDay(long var1) {
        if (var1 < 0L) {
            var1 = -var1;
            this.getGameRules().setGameRule("doDaylightCycle", "false");
        } else {
            this.getGameRules().setGameRule("doDaylightCycle", "true");
        }

        super.setTimeOfDay(var1);
    }
}

