package net.minecraft.client.world;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.particle.FireworksParticles__Starter;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.sound.MinecartSoundInstance;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.world.chunk.ClientChunkCache;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.DisconnectPacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.Logger;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.storage.EmptyWorldStorage;

@Environment(EnvType.CLIENT)
public class ClientWorld extends World {
    private ClientNetworkHandler networkHandler;
    private ClientChunkCache chunkCache;
    private Int2ObjectHashMap entitiesByNetworkId = new Int2ObjectHashMap();
    private Set forcedEntities = new HashSet();
    private Set pendingEntities = new HashSet();
    private final Minecraft minecraft = Minecraft.getInstance();
    private final Set lastTickingChunks = new HashSet();

    public ClientWorld(ClientNetworkHandler var1, WorldSettings var2, int var3, int var4, Profiler var5, Logger var6) {
        super(new EmptyWorldStorage(), "MpServer", Dimension.fromId(var3), var2, var5, var6);
        this.networkHandler = var1;
        this.difficulty = var4;
        this.setSpawnPoint(8, 64, 8);
        this.savedDataStorage = var1.savedDataStorage;
    }

    @Override
    public void tick() {
        super.tick();
        this.setTime(this.getTime() + 1L);
        if (this.getGameRules().getBoolean("doDaylightCycle")) {
            this.setTimeOfDay(this.getTimeOfDay() + 1L);
        }

        this.profiler.push("reEntryProcessing");

        for (int var1 = 0; var1 < 10 && !this.pendingEntities.isEmpty(); var1++) {
            Entity var2 = (Entity)this.pendingEntities.iterator().next();
            this.pendingEntities.remove(var2);
            if (!this.entities.contains(var2)) {
                this.addEntity(var2);
            }
        }

        this.profiler.swap("connection");
        this.networkHandler.tick();
        this.profiler.swap("chunkCache");
        this.chunkCache.tick();
        this.profiler.swap("tiles");
        this.tickChunks();
        this.profiler.pop();
    }

    public void clearBlockResets(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    @Override
    protected ChunkSource createChunkCache() {
        this.chunkCache = new ClientChunkCache(this);
        return this.chunkCache;
    }

    @Override
    protected void tickChunks() {
        super.tickChunks();
        this.lastTickingChunks.retainAll(this.tickingChunks);
        if (this.lastTickingChunks.size() == this.tickingChunks.size()) {
            this.lastTickingChunks.clear();
        }

        int var1 = 0;

        for (ChunkPos var3 : this.tickingChunks) {
            if (!this.lastTickingChunks.contains(var3)) {
                int var4 = var3.x * 16;
                int var5 = var3.z * 16;
                this.profiler.push("getChunk");
                WorldChunk var6 = this.getChunkAt(var3.x, var3.z);
                this.tickAmbienceAndLight(var4, var5, var6);
                this.profiler.pop();
                this.lastTickingChunks.add(var3);
                if (++var1 >= 10) {
                    return;
                }
            }
        }
    }

    public void updateChunk(int var1, int var2, boolean var3) {
        if (var3) {
            this.chunkCache.loadChunk(var1, var2);
        } else {
            this.chunkCache.unloadChunk(var1, var2);
        }

        if (!var3) {
            this.notifyRegionChanged(var1 * 16, 0, var2 * 16, var1 * 16 + 15, 256, var2 * 16 + 15);
        }
    }

    @Override
    public boolean addEntity(Entity var1) {
        boolean var2 = super.addEntity(var1);
        this.forcedEntities.add(var1);
        if (!var2) {
            this.pendingEntities.add(var1);
        }

        return var2;
    }

    @Override
    public void removeEntity(Entity var1) {
        super.removeEntity(var1);
        this.forcedEntities.remove(var1);
    }

    @Override
    protected void notifyEntityAdded(Entity var1) {
        super.notifyEntityAdded(var1);
        if (this.pendingEntities.contains(var1)) {
            this.pendingEntities.remove(var1);
        }
    }

    @Override
    protected void notifyEntityRemoved(Entity var1) {
        super.notifyEntityRemoved(var1);
        boolean var2 = false;
        if (this.forcedEntities.contains(var1)) {
            if (var1.isAlive()) {
                this.pendingEntities.add(var1);
                var2 = true;
            } else {
                this.forcedEntities.remove(var1);
            }
        }

        if (EntityRenderDispatcher.INSTANCE.getRenderer(var1).isStatic() && !var2) {
            this.minecraft.worldRenderer.notifyEntityChanged();
        }
    }

    public void forceEntity(int var1, Entity var2) {
        Entity var3 = this.getEntity(var1);
        if (var3 != null) {
            this.removeEntity(var3);
        }

        this.forcedEntities.add(var2);
        var2.networkId = var1;
        if (!this.addEntity(var2)) {
            this.pendingEntities.add(var2);
        }

        this.entitiesByNetworkId.put(var1, var2);
        if (EntityRenderDispatcher.INSTANCE.getRenderer(var2).isStatic()) {
            this.minecraft.worldRenderer.notifyEntityChanged();
        }
    }

    @Override
    public Entity getEntity(int var1) {
        return var1 == this.minecraft.player.networkId ? this.minecraft.player : (Entity)this.entitiesByNetworkId.get(var1);
    }

    public Entity removeEntity(int var1) {
        Entity var2 = (Entity)this.entitiesByNetworkId.remove(var1);
        if (var2 != null) {
            this.forcedEntities.remove(var2);
            this.removeEntity(var2);
        }

        return var2;
    }

    public boolean setBlockWithMetadataFromPacket(int var1, int var2, int var3, Block var4, int var5) {
        this.clearBlockResets(var1, var2, var3, var1, var2, var3);
        return super.setBlockWithMetadata(var1, var2, var3, var4, var5, 3);
    }

    @Override
    public void disconnect() {
        this.networkHandler.sendPacketAndDisconnect(new DisconnectPacket("Quitting"));
    }

    @Override
    public Tickable createSoundInstance(MinecartEntity var1) {
        return new MinecartSoundInstance(this.minecraft.soundEngine, var1, this.minecraft.player);
    }

    @Override
    protected void tickWeather() {
        if (!this.dimension.noSky) {
            this.prevRain = this.rain;
            if (this.data.isRaining()) {
                this.rain = (float)(this.rain + 0.01);
            } else {
                this.rain = (float)(this.rain - 0.01);
            }

            if (this.rain < 0.0F) {
                this.rain = 0.0F;
            }

            if (this.rain > 1.0F) {
                this.rain = 1.0F;
            }

            this.prevThunder = this.thunder;
            if (this.data.isThundering()) {
                this.thunder = (float)(this.thunder + 0.01);
            } else {
                this.thunder = (float)(this.thunder - 0.01);
            }

            if (this.thunder < 0.0F) {
                this.thunder = 0.0F;
            }

            if (this.thunder > 1.0F) {
                this.thunder = 1.0F;
            }
        }
    }

    public void doRandomDisplayTicks(int var1, int var2, int var3) {
        byte var4 = 16;
        Random var5 = new Random();

        for (int var6 = 0; var6 < 1000; var6++) {
            int var7 = var1 + this.random.nextInt(var4) - this.random.nextInt(var4);
            int var8 = var2 + this.random.nextInt(var4) - this.random.nextInt(var4);
            int var9 = var3 + this.random.nextInt(var4) - this.random.nextInt(var4);
            Block var10 = this.getBlock(var7, var8, var9);
            if (var10.getMaterial() == Material.AIR) {
                if (this.random.nextInt(8) > var8 && this.dimension.hasFog()) {
                    this.addParticle(
                        "depthsuspend", var7 + this.random.nextFloat(), var8 + this.random.nextFloat(), var9 + this.random.nextFloat(), 0.0, 0.0, 0.0
                    );
                }
            } else {
                var10.randomDisplayTick(this, var7, var8, var9, var5);
            }
        }
    }

    public void unloadEntities() {
        this.entities.removeAll(this.entitiesToRemove);

        for (int var1 = 0; var1 < this.entitiesToRemove.size(); var1++) {
            Entity var2 = (Entity)this.entitiesToRemove.get(var1);
            int var3 = var2.chunkX;
            int var4 = var2.chunkZ;
            if (var2.inChunk && this.isChunkLoadedAt(var3, var4)) {
                this.getChunkAt(var3, var4).removeEntity(var2);
            }
        }

        for (int var5 = 0; var5 < this.entitiesToRemove.size(); var5++) {
            this.notifyEntityRemoved((Entity)this.entitiesToRemove.get(var5));
        }

        this.entitiesToRemove.clear();

        for (int var6 = 0; var6 < this.entities.size(); var6++) {
            Entity var7 = (Entity)this.entities.get(var6);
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
                if (var7.inChunk && this.isChunkLoadedAt(var8, var9)) {
                    this.getChunkAt(var8, var9).removeEntity(var7);
                }

                this.entities.remove(var6--);
                this.notifyEntityRemoved(var7);
            }
        }
    }

    @Override
    public CrashReportCategory populateCrashReport(CrashReport var1) {
        CrashReportCategory var2 = super.populateCrashReport(var1);
        var2.add("Forced entities", new ClientWorld__93727647(this));
        var2.add("Retry entities", new ClientWorld__02347192(this));
        var2.add("Server brand", new ClientWorld__92397237(this));
        var2.add("Server type", new ClientWorld__83207220(this));
        return var2;
    }

    @Override
    public void playSound(double var1, double var3, double var5, String var7, float var8, float var9, boolean var10, SoundCategory var11) {
        float var12 = 16.0F;
        if (var8 > 1.0F) {
            var12 *= var8;
        }

        double var13 = this.minecraft.camera.squaredDistanceTo(var1, var3, var5);
        if (var13 < var12 * var12) {
            if (var10 && var13 > 100.0) {
                double var15 = Math.sqrt(var13) / 40.0;
                this.minecraft.soundEngine.playLater(var7, (float)var1, (float)var3, (float)var5, var8, var9, (int)Math.round(var15 * 20.0), var11);
            } else {
                this.minecraft.soundEngine.play(var7, (float)var1, (float)var3, (float)var5, var8, var9, var11);
            }
        }
    }

    @Override
    public void addFireworksParticle(double var1, double var3, double var5, double var7, double var9, double var11, NbtCompound var13) {
        this.minecraft.particleManager.add(new FireworksParticles__Starter(this, var1, var3, var5, var7, var9, var11, this.minecraft.particleManager, var13));
    }

    public void setScoreboard(Scoreboard var1) {
        this.scoreboard = var1;
    }

    @Override
    public void setTimeOfDay(long var1) {
        if (var1 < 0L) {
            var1 = -var1;
            this.getGameRules().set("doDaylightCycle", "false");
        } else {
            this.getGameRules().set("doDaylightCycle", "true");
        }

        super.setTimeOfDay(var1);
    }
}

