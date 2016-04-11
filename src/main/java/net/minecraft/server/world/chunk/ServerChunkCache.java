package net.minecraft.server.world.chunk;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerChunkCache implements ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Set<Long> chunksToUnload = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final ChunkGenerator generator;
    private final ChunkStorage storage;
    private final Long2ObjectHashMap<WorldChunk> chunksByPos = new Long2ObjectHashMap<>();
    private final List<WorldChunk> chunks = Lists.newArrayList();
    private final ServerWorld world;

    public ServerChunkCache(ServerWorld serverWorld, ChunkStorage chunkStorage, ChunkGenerator chunkGenerator) {
        this.world = serverWorld;
        this.storage = chunkStorage;
        this.generator = chunkGenerator;
    }

    public List<WorldChunk> getLoadedChunks() {
        return this.chunks;
    }

    public void unloadChunk(int i, int j) {
        if (this.world.dimension.canChunkUnload(i, j)) {
            this.chunksToUnload.add(ChunkPos.toLong(i, j));
        }
    }

    public void unloadAllChunks() {
        for (WorldChunk worldChunk : this.chunks) {
            this.unloadChunk(worldChunk.chunkX, worldChunk.chunkZ);
        }
    }

    @Nullable
    @Override
    public WorldChunk getLoadedChunk(int i, int j) {
        long l = ChunkPos.toLong(i, j);
        WorldChunk worldChunk = this.chunksByPos.get(l);
        this.chunksToUnload.remove(l);
        return worldChunk;
    }

    @Nullable
    public WorldChunk getGeneratedChunk(int i, int j) {
        WorldChunk worldChunk = this.getLoadedChunk(i, j);
        if (worldChunk == null) {
            worldChunk = this.loadChunkFromStorage(i, j);
            if (worldChunk != null) {
                this.chunksByPos.put(ChunkPos.toLong(i, j), worldChunk);
                this.chunks.add(worldChunk);
                worldChunk.load();
                worldChunk.populate(this, this.generator);
            }
        }

        return worldChunk;
    }

    @Override
    public WorldChunk getChunk(int i, int j) {
        WorldChunk worldChunk = this.getGeneratedChunk(i, j);
        if (worldChunk == null) {
            long l = ChunkPos.toLong(i, j);
            worldChunk = this.loadChunkFromStorage(i, j);
            if (worldChunk == null) {
                try {
                    worldChunk = this.generator.generateChunk(i, j);
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Exception generating new chunk");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk to be generated");
                    crashReportCategory.add("Location", String.format("%d,%d", i, j));
                    crashReportCategory.add("Position hash", l);
                    crashReportCategory.add("Generator", this.generator);
                    throw new CrashException(crashReport);
                }
            }

            this.chunksByPos.put(l, worldChunk);
            this.chunks.add(worldChunk);
            worldChunk.load();
            worldChunk.populate(this, this.generator);
        }

        return worldChunk;
    }

    @Nullable
    private WorldChunk loadChunkFromStorage(int i, int j) {
        try {
            WorldChunk worldChunk = this.storage.loadChunk(this.world, i, j);
            if (worldChunk != null) {
                worldChunk.setLastSaveTime(this.world.getTime());
                this.generator.placeStructures(worldChunk, i, j);
            }

            return worldChunk;
        } catch (Exception exception) {
            LOGGER.error("Couldn't load chunk", exception);
            return null;
        }
    }

    private void saveEntities(WorldChunk worldChunk) {
        try {
            this.storage.saveEntities(this.world, worldChunk);
        } catch (Exception exception) {
            LOGGER.error("Couldn't save entities", exception);
        }
    }

    private void saveChunk(WorldChunk worldChunk) {
        try {
            worldChunk.setLastSaveTime(this.world.getTime());
            this.storage.saveChunk(this.world, worldChunk);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't save chunk", iOException);
        } catch (SessionLockException sessionLockException) {
            LOGGER.error("Couldn't save chunk; already in use by another instance of Minecraft?", sessionLockException);
        }
    }

    public boolean save(boolean bl) {
        int i = 0;
        List<WorldChunk> list = Lists.newArrayList(this.chunks);

        for (int j = 0; j < list.size(); j++) {
            WorldChunk worldChunk = list.get(j);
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

    public void flush() {
        this.storage.flush();
    }

    @Override
    public boolean tick() {
        if (!this.world.savingDisabled) {
            for (int i = 0; i < 100; i++) {
                if (!this.chunksToUnload.isEmpty()) {
                    Long long_ = this.chunksToUnload.iterator().next();
                    WorldChunk worldChunk = this.chunksByPos.get(long_);
                    if (worldChunk != null) {
                        worldChunk.unload();
                        this.saveChunk(worldChunk);
                        this.saveEntities(worldChunk);
                        this.chunksByPos.remove(long_);
                        this.chunks.remove(worldChunk);
                    }

                    this.chunksToUnload.remove(long_);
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
        return "ServerChunkCache: " + this.chunksByPos.size() + " Drop: " + this.chunksToUnload.size();
    }

    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        return this.generator.getSpawnEntries(mobCategory, blockPos);
    }

    @Nullable
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos) {
        return this.generator.findNearestStructure(world, string, blockPos);
    }

    public int size() {
        return this.chunksByPos.size();
    }

    public boolean isChunkLoaded(int i, int j) {
        return this.chunksByPos.contains(ChunkPos.toLong(i, j));
    }
}

