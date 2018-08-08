package net.minecraft.server.world.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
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
    private WorldChunk lastChunk;
    private final WorldGenScheduler scheduler;
    private final TaskManager<ChunkPos, ChunkStatus, ProtoChunk> taskManager;
    private final ServerWorld world;
    private final BlockableEventLoop runner;

    public ServerChunkCache(ServerWorld serverWorld, ChunkStorage chunkStorage, ChunkGenerator<?> chunkGenerator, BlockableEventLoop blockableEventLoop) {
        this.world = serverWorld;
        this.storage = chunkStorage;
        this.generator = chunkGenerator;
        this.runner = blockableEventLoop;
        this.scheduler = new WorldGenScheduler(2, serverWorld, chunkGenerator, chunkStorage, blockableEventLoop);
        this.taskManager = new TaskManager<>(this.scheduler);
    }

    public Collection<WorldChunk> getLoadedChunks() {
        return this.chunks.values();
    }

    public void unloadChunk(WorldChunk worldChunk) {
        if (this.world.dimension.canChunkUnload(worldChunk.chunkX, worldChunk.chunkZ)) {
            this.chunksToUnload.add(ChunkPos.toLong(worldChunk.chunkX, worldChunk.chunkZ));
        }
    }

    public void unloadAllChunks() {
        for (WorldChunk worldChunk : this.chunks.values()) {
            this.unloadChunk(worldChunk);
        }
    }

    public void reloadChunk(int i, int j) {
        this.chunksToUnload.remove(ChunkPos.toLong(i, j));
    }

    @Nullable
    @Override
    public WorldChunk getChunk(int i, int j, boolean bl, boolean bl2) {
        WorldChunk worldChunk;
        synchronized (this.storage) {
            if (this.lastChunk != null && this.lastChunk.getPos().x == i && this.lastChunk.getPos().z == j) {
                return this.lastChunk;
            }

            long l = ChunkPos.toLong(i, j);
            worldChunk = this.chunks.get(l);
            if (worldChunk != null) {
                this.lastChunk = worldChunk;
                return worldChunk;
            }

            if (bl) {
                try {
                    worldChunk = this.storage.loadChunk(this.world, i, j, worldChunkx -> {
                        worldChunkx.setLastSaveTime(this.world.getTime());
                        this.chunks.put(ChunkPos.toLong(i, j), worldChunkx);
                    });
                } catch (Exception exception) {
                    LOGGER.error("Couldn't load chunk", exception);
                }
            }
        }

        if (worldChunk != null) {
            this.runner.executeTask(worldChunk::load);
            return worldChunk;
        }

        if (bl2) {
            try {
                this.taskManager.startBatch();
                this.taskManager.addToBatch(new ChunkPos(i, j));
                CompletableFuture<ProtoChunk> completableFuture = this.taskManager.endBatch();
                return completableFuture.thenApply(this::finalizeChunk).join();
            } catch (RuntimeException runtimeException) {
                throw this.createChunkGenerationCrashException(i, j, runtimeException);
            }
        } else {
            return null;
        }
    }

    @Override
    public ChunkAccess getChunkForWorldGen(int i, int j, boolean bl) {
        ChunkAccess chunkAccess = this.getChunk(i, j, true, false);
        return chunkAccess != null ? chunkAccess : this.scheduler.getResult(new ChunkPos(i, j), bl);
    }

    public CompletableFuture<ProtoChunk> generateChunks(Iterable<ChunkPos> iterable, Consumer<WorldChunk> consumer) {
        this.taskManager.startBatch();

        for (ChunkPos chunkPos : iterable) {
            WorldChunk worldChunk = this.getChunk(chunkPos.x, chunkPos.z, true, false);
            if (worldChunk != null) {
                consumer.accept(worldChunk);
            } else {
                this.taskManager.addToBatch(chunkPos).thenApply(this::finalizeChunk).thenAccept(consumer);
            }
        }

        return this.taskManager.endBatch();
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
            this.lastChunk = worldChunk2;
        }

        this.runner.executeTask(worldChunk2::load);
        return worldChunk2;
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
        this.scheduler.tick(() -> true);
        synchronized (this.storage) {
            for (WorldChunk worldChunk : this.chunks.values()) {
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
    }

    @Override
    public void close() {
        try {
            this.taskManager.close();
        } catch (InterruptedException interruptedException) {
            LOGGER.error("Couldn't stop taskManager", interruptedException);
        }
    }

    public void flush() {
        synchronized (this.storage) {
            this.storage.flush();
        }
    }

    @Override
    public boolean tick(BooleanSupplier booleanSupplier) {
        if (!this.world.savingDisabled) {
            if (!this.chunksToUnload.isEmpty()) {
                Iterator<Long> iterator = this.chunksToUnload.iterator();

                for (int i = 0; iterator.hasNext() && (booleanSupplier.getAsBoolean() || i < 200 || this.chunksToUnload.size() > 2000); iterator.remove()) {
                    Long long_ = iterator.next();
                    synchronized (this.storage) {
                        WorldChunk worldChunk = this.chunks.get(long_);
                        if (worldChunk != null) {
                            worldChunk.unload();
                            this.saveChunk(worldChunk);
                            this.chunks.remove(long_);
                            this.lastChunk = null;
                            i++;
                        }
                    }
                }
            }

            this.scheduler.tick(booleanSupplier);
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
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, int i, boolean bl) {
        return this.generator.findNearestStructure(world, string, blockPos, i, bl);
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
}

