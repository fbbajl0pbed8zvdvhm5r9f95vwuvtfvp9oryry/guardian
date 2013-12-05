package net.minecraft.client.world;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1341;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.sound.MinecartMovingSoundInstance;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.IntObjectStorage;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.ServerBrandProvider;
import net.minecraft.util.crash.provider.ServerTypeProvider;
import net.minecraft.util.crash.provider.world.ForcedEntitiesProvider;
import net.minecraft.util.crash.provider.world.RetryEntitiesProvider;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.EmptySaveHandler;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkProvider;
import net.minecraft.world.chunk.ClientChunkProvider;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.level.LevelInfo;

@Environment(EnvType.CLIENT)
public class ClientWorld extends World {
    private ClientPlayNetworkHandler clientNetHandler;
    private ClientChunkProvider clientChunkCache;
    private IntObjectStorage field_1663 = new IntObjectStorage();
    private Set world = new HashSet();
    private Set entitiesForSpawn = new HashSet();
    private final MinecraftClient client = MinecraftClient.getInstance();
    private final Set previousChunkPos = new HashSet();

    public ClientWorld(ClientPlayNetworkHandler var1, LevelInfo var2, int var3, Difficulty var4, Profiler var5) {
        super(new EmptySaveHandler(), "MpServer", Dimension.getById(var3), var2, var5);
        this.clientNetHandler = var1;
        this.difficulty = var4;
        this.setSpawnPos(8, 64, 8);
        this.persistentStateManager = var1.stateManager;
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

        this.profiler.swap("connection");
        this.clientNetHandler.tick();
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

        if (EntityRenderDispatcher.INSTANCE.getRenderer(var1).method_6916() && !var2) {
            this.client.worldRenderer.method_6413();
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

        this.field_1663.set(var1, var2);
        if (EntityRenderDispatcher.INSTANCE.getRenderer(var2).method_6916()) {
            this.client.worldRenderer.method_6413();
        }
    }

    @Override
    public Entity getEntityById(int var1) {
        return var1 == this.client.field_3805.getEntityId() ? this.client.field_3805 : (Entity)this.field_1663.get(var1);
    }

    public Entity removeEntity(int var1) {
        Entity var2 = (Entity)this.field_1663.remove(var1);
        if (var2 != null) {
            this.world.remove(var2);
            this.removeEntity(var2);
        }

        return var2;
    }

    public boolean method_1257(int var1, int var2, int var3, Block var4, int var5) {
        this.method_1251(var1, var2, var3, var1, var2, var3);
        return super.setBlock(var1, var2, var3, var4, var5, 3);
    }

    @Override
    public void disconnect() {
        this.clientNetHandler.getClientConnection().disconnect(new LiteralText("Quitting"));
    }

    @Override
    protected void tickWeather() {
        if (!this.dimension.hasNoSkylight) {
            ;
        }
    }

    @Override
    protected int getNextMapId() {
        return this.client.options.viewDistance;
    }

    public void spawnRandomParticles(int var1, int var2, int var3) {
        byte var4 = 16;
        Random var5 = new Random();

        for (int var6 = 0; var6 < 1000; var6++) {
            int var7 = var1 + this.random.nextInt(var4) - this.random.nextInt(var4);
            int var8 = var2 + this.random.nextInt(var4) - this.random.nextInt(var4);
            int var9 = var3 + this.random.nextInt(var4) - this.random.nextInt(var4);
            Block var10 = this.getBlock(var7, var8, var9);
            if (var10.getMaterial() == Material.AIR) {
                if (this.random.nextInt(8) > var8 && this.dimension.hasVoidFog()) {
                    this.spawnParticle(
                        "depthsuspend", var7 + this.random.nextFloat(), var8 + this.random.nextFloat(), var9 + this.random.nextFloat(), 0.0, 0.0, 0.0
                    );
                }
            } else {
                var10.spawnParticles(this, var7, var8, var9, var5);
            }
        }
    }

    public void clearEntities() {
        this.loadedEntities.removeAll(this.unloadedEntities);

        for (int var1 = 0; var1 < this.unloadedEntities.size(); var1++) {
            Entity var2 = (Entity)this.unloadedEntities.get(var1);
            int var3 = var2.chunkX;
            int var4 = var2.chunkZ;
            if (var2.updateNeeded && this.isChunkInsideSpawnChunks(var3, var4)) {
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
                if (var7.updateNeeded && this.isChunkInsideSpawnChunks(var8, var9)) {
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
        var2.add("Forced entities", new ForcedEntitiesProvider(this));
        var2.add("Retry entities", new RetryEntitiesProvider(this));
        var2.add("Server brand", new ServerBrandProvider(this));
        var2.add("Server type", new ServerTypeProvider(this));
        return var2;
    }

    @Override
    public void playSound(double var1, double var3, double var5, String var7, float var8, float var9, boolean var10) {
        double var11 = this.client.field_6279.squaredDistanceTo(var1, var3, var5);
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

