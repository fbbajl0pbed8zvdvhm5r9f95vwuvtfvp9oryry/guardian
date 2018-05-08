package net.minecraft.server.world.chunk;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.TaskManager;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerChunkCache implements ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private final LongSet chunksToUnload = new LongOpenHashSet();
    private final ChunkGenerator<?> generator;
    private final ChunkStorage storage;
    private final Long2ObjectMap<WorldChunk> chunks = Long2ObjectMaps.synchronize(new ChunkMap(8192));
    private final WorldGenScheduler scheduler;
    private final TaskManager<ChunkPos, ChunkStatus, ChunkAccess> taskManager;
    private final ServerWorld world;

    public ServerChunkCache(ServerWorld serverWorld, ChunkStorage chunkStorage, ChunkGenerator<?> chunkGenerator, BlockableEventLoop blockableEventLoop) {
        this.world = serverWorld;
        this.storage = chunkStorage;
        this.generator = chunkGenerator;
        this.scheduler = new WorldGenScheduler(2, serverWorld, chunkGenerator, chunkStorage, blockableEventLoop);
        this.taskManager = new TaskManager<>(this.scheduler);
    }

    public Collection<WorldChunk> getLoadedChunks() {
        return this.chunks.values();
    }

    public void unloadChunk(WorldChunk worldChunk) {
        if (this.world.dimension.canChunkUnload(worldChunk.chunkX, worldChunk.chunkZ)) {
            this.chunksToUnload.add(ChunkPos.toLong(worldChunk.chunkX, worldChunk.chunkZ));
            worldChunk.removed = true;
        }
    }

    public void unloadAllChunks() {
        for (WorldChunk worldChunk : this.chunks.values()) {
            this.unloadChunk(worldChunk);
        }
    }

    @Nullable
    @Override
    public WorldChunk getLoadedChunk(int i, int j) {
        long l = ChunkPos.toLong(i, j);
        WorldChunk worldChunk = this.chunks.get(l);
        if (worldChunk != null) {
            worldChunk.removed = false;
        }

        return worldChunk;
    }

    @Nullable
    private WorldChunk loadChunkFromStorage(int i, int j) {
        try {
            WorldChunk worldChunk = this.storage.loadChunk(this.world, i, j, worldChunkx -> {
                worldChunkx.setLastSaveTime(this.world.getTime());
                this.chunks.put(ChunkPos.toLong(i, j), worldChunkx);
            });
            if (worldChunk != null) {
                worldChunk.load();
            }

            return worldChunk;
        } catch (Exception exception) {
            LOGGER.error("Couldn't load chunk", exception);
            return null;
        }
    }

    @Nullable
    public WorldChunk getGeneratedChunk(int i, int j) {
        synchronized (this.chunks) {
            WorldChunk worldChunk = this.getLoadedChunk(i, j);
            return worldChunk != null ? worldChunk : this.loadChunkFromStorage(i, j);
        }
    }

    @Override
    public WorldChunk getChunk(int i, int j) {
        WorldChunk worldChunk = this.getGeneratedChunk(i, j);
        if (worldChunk != null) {
            return worldChunk;
        }

        try {
            return this.getChunkGenerationFuture(i, j).get();
        } catch (InterruptedException | ExecutionException exception) {
            throw this.createChunkGenerationCrashException(i, j, exception);
        }
    }

    @Override
    public ChunkAccess getChunkForWorldGen(int i, int j) {
        synchronized (this.chunks) {
            ChunkAccess chunkAccess = this.chunks.get(ChunkPos.toLong(i, j));
            if (chunkAccess != null) {
                return chunkAccess;
            }

            chunkAccess = this.loadChunkFromStorage(i, j);
            if (chunkAccess != null) {
                return chunkAccess;
            }
        }

        return this.scheduler.getResult(new ChunkPos(i, j));
    }

    public CompletableFuture<ChunkAccess> generateChunks(Iterable<ChunkPos> iterable, Consumer<WorldChunk> consumer) {
        this.taskManager.startBatch();

        for (ChunkPos chunkPos : iterable) {
            WorldChunk worldChunk = this.getGeneratedChunk(chunkPos.x, chunkPos.z);
            if (worldChunk != null) {
                consumer.accept(worldChunk);
            } else {
                this.taskManager.addToBatch(chunkPos).thenApply(this::finalizeChunk).thenAccept(consumer);
            }
        }

        return this.taskManager.endBatch();
    }

    private CompletableFuture<WorldChunk> getChunkGenerationFuture(int i, int j) {
        this.taskManager.startBatch();
        this.taskManager.addToBatch(new ChunkPos(i, j));
        CompletableFuture<ChunkAccess> completableFuture = this.taskManager.endBatch();
        return completableFuture.thenApply(this::finalizeChunk);
    }

    private CrashException createChunkGenerationCrashException(int i, int j, Throwable throwable) {
        CrashReport crashReport = CrashReport.of(throwable, "Exception generating new chunk");
        CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk to be generated");
        crashReportCategory.add("Location", String.format("%d,%d", i, j));
        crashReportCategory.add("Position hash", ChunkPos.toLong(i, j));
        crashReportCategory.add("Generator", this.generator);
        return new CrashException(crashReport);
    }

    private WorldChunk finalizeChunk(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        long l = ChunkPos.toLong(i, j);
        WorldChunk worldChunk2;
        synchronized (this.chunks) {
            WorldChunk worldChunk = this.chunks.get(l);
            if (worldChunk != null) {
                return worldChunk;
            }

            if (chunkAccess instanceof WorldChunk) {
                worldChunk2 = (WorldChunk)chunkAccess;
            } else {
                if (!(chunkAccess instanceof ProtoChunk)) {
                    throw new IllegalStateException();
                }

                worldChunk2 = new WorldChunk(this.world, (ProtoChunk)chunkAccess, i, j);
            }

            this.chunks.put(l, worldChunk2);
        }

        worldChunk2.load();
        return worldChunk2;
    }

    private void saveEntities(WorldChunk worldChunk) {
        try {
            this.storage.saveEntities(this.world, worldChunk);
        } catch (Exception exception) {
            LOGGER.error("Couldn't save entities", exception);
        }
    }

    private void saveChunk(ChunkAccess chunkAccess) {
        try {
            chunkAccess.setLastSaveTime(this.world.getTime());
            this.storage.saveChunk(this.world, chunkAccess);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't save chunk", iOException);
        } catch (SessionLockException sessionLockException) {
            LOGGER.error("Couldn't save chunk; already in use by another instance of Minecraft?", sessionLockException);
        }
    }

    public boolean save(boolean bl) {
        int i = 0;
        this.scheduler.submit(chunkAccess -> {
            if (chunkAccess != null && chunkAccess.isDirty()) {
                this.saveChunk(chunkAccess);
                chunkAccess.setDirty(false);
            }
        });

        for (WorldChunk worldChunk : Lists.newArrayList(this.chunks.values())) {
            if (bl) {
                this.saveEntities(worldChunk);
            }

            if (worldChunk.shouldSave(bl)) {
                this.saveChunk(worldChunk);
                worldChunk.setDirty(false);
                if (++i == 24 && !bl) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public void close() {
        try {
            this.taskManager.close();
        } catch (InterruptedException | ExecutionException exception) {
            LOGGER.error("Couldn't stop taskManager", exception);
        }
    }

    public void flush() {
        this.storage.flush();
    }

    @Override
    public boolean tick() {
        if (!this.world.savingDisabled) {
            if (!this.chunksToUnload.isEmpty()) {
                Iterator<Long> iterator = this.chunksToUnload.iterator();

                for (int i = 0; i < 100 && iterator.hasNext(); iterator.remove()) {
                    Long long_ = iterator.next();
                    WorldChunk worldChunk = this.chunks.get(long_);
                    if (worldChunk != null && worldChunk.removed) {
                        worldChunk.unload();
                        this.saveChunk(worldChunk);
                        this.saveEntities(worldChunk);
                        this.chunks.remove(long_);
                        i++;
                    }
                }
            }

            this.storage.tick();
        }

        return false;
    }

    public boolean shouldSave() {
        return !this.world.savingDisabled;
    }

    @Override
    public String getDebugInfo() {
        return "ServerChunkCache: " + this.chunks.size() + " Drop: " + this.chunksToUnload.size();
    }

    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        return this.generator.getSpawnEntries(mobCategory, blockPos);
    }

    public int tickSpawners(World world, boolean bl, boolean bl2) {
        return this.generator.tickSpawners(world, bl, bl2);
    }

    @Nullable
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl, int i) {
        return this.generator.findNearestStructure(world, string, blockPos, bl, i);
    }

    @Override
    public ChunkGenerator<?> getGenerator() {
        return this.generator;
    }

    public int size() {
        return this.chunks.size();
    }

    public boolean isChunkLoaded(int i, int j) {
        return this.chunks.containsKey(ChunkPos.toLong(i, j));
    }

    @Override
    public boolean doesChunkExist(int i, int j) {
        return this.chunks.containsKey(ChunkPos.toLong(i, j)) || this.storage.doesChunkExist(i, j);
    }
}

