package net.minecraft.server.world.chunk;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerChunkCache implements ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private Set<Long> chunksToUnload = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private WorldChunk empty;
    private ChunkSource generator;
    private ChunkStorage storage;
    public boolean forceLoad = true;
    private Long2ObjectHashMap<WorldChunk> chunksByPos = new Long2ObjectHashMap<>();
    private List<WorldChunk> chunks = Lists.newArrayList();
    private ServerWorld world;

    public ServerChunkCache(ServerWorld serverWorld, ChunkStorage chunkStorage, ChunkSource chunkSource) {
        this.empty = new EmptyChunk(serverWorld, 0, 0);
        this.world = serverWorld;
        this.storage = chunkStorage;
        this.generator = chunkSource;
    }

    @Override
    public boolean hasChunk(int i, int j) {
        return this.chunksByPos.contains(ChunkPos.toLong(i, j));
    }

    public List<WorldChunk> getChunks() {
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

    public WorldChunk loadChunk(int i, int j) {
        int k = this.world.m_30836128();
        if (k > 0) {
            LOGGER.warn("There were " + k + " entity removals pending!");
        }

        this.world.m_07097049();
        long l = ChunkPos.toLong(i, j);
        this.chunksToUnload.remove(l);
        WorldChunk worldChunk = this.chunksByPos.get(l);
        if (worldChunk == null) {
            worldChunk = this.loadChunkFromStorage(i, j);
            if (worldChunk == null) {
                if (this.generator == null) {
                    worldChunk = this.empty;
                } else {
                    try {
                        worldChunk = this.generator.getChunk(i, j);
                    } catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.of(throwable, "Exception generating new chunk");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk to be generated");
                        crashReportCategory.add("Location", String.format("%d,%d", i, j));
                        crashReportCategory.add("Position hash", l);
                        crashReportCategory.add("Generator", this.generator.getDebugInfo());
                        throw new CrashException(crashReport);
                    }
                }
            }

            this.chunksByPos.put(l, worldChunk);
            this.chunks.add(worldChunk);
            worldChunk.load();
            worldChunk.populate(this, this, i, j);
        }

        return worldChunk;
    }

    @Override
    public WorldChunk getChunk(int i, int j) {
        WorldChunk worldChunk = this.chunksByPos.get(ChunkPos.toLong(i, j));
        if (worldChunk == null) {
            return !this.world.isSearchingSpawnPoint() && !this.forceLoad ? this.empty : this.loadChunk(i, j);
        } else {
            return worldChunk;
        }
    }

    private WorldChunk loadChunkFromStorage(int i, int j) {
        if (this.storage == null) {
            return null;
        }

        try {
            WorldChunk worldChunk = this.storage.loadChunk(this.world, i, j);
            if (worldChunk != null) {
                worldChunk.setLastSaveTime(this.world.getTime());
                if (this.generator != null) {
                    this.generator.placeStructures(worldChunk, i, j);
                }
            }

            return worldChunk;
        } catch (Exception exception) {
            LOGGER.error("Couldn't load chunk", exception);
            return null;
        }
    }

    private void saveEntities(WorldChunk worldChunk) {
        if (this.storage != null) {
            try {
                this.storage.saveEntities(this.world, worldChunk);
            } catch (Exception exception) {
                LOGGER.error("Couldn't save entities", exception);
            }
        }
    }

    private void saveChunk(WorldChunk worldChunk) {
        if (this.storage != null) {
            try {
                worldChunk.setLastSaveTime(this.world.getTime());
                this.storage.saveChunk(this.world, worldChunk);
            } catch (IOException iOException) {
                LOGGER.error("Couldn't save chunk", iOException);
            } catch (SessionLockException sessionLockException) {
                LOGGER.error("Couldn't save chunk; already in use by another instance of Minecraft?", sessionLockException);
            }
        }
    }

    @Override
    public void populateChunk(ChunkSource chunkSource, int i, int j) {
        WorldChunk worldChunk = this.getChunk(i, j);
        if (!worldChunk.isTerrainPopulated()) {
            worldChunk.populateLight();
            if (this.generator != null) {
                this.generator.populateChunk(chunkSource, i, j);
                worldChunk.markDirty();
            }
        }
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource chunkSource, WorldChunk worldChunk, int i, int j) {
        if (this.generator != null && this.generator.populateChunkAfterTerrain(chunkSource, worldChunk, i, j)) {
            WorldChunk worldChunk2 = this.getChunk(i, j);
            worldChunk2.markDirty();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean save(boolean bl, ProgressListener progressListener) {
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

    @Override
    public void flush() {
        if (this.storage != null) {
            this.storage.flush();
        }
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

            if (this.storage != null) {
                this.storage.tick();
            }
        }

        return this.generator.tick();
    }

    @Override
    public boolean shouldSave() {
        return !this.world.savingDisabled;
    }

    @Override
    public String getDebugInfo() {
        return "ServerChunkCache: " + this.chunksByPos.size() + " Drop: " + this.chunksToUnload.size();
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        return this.generator.getSpawnEntries(mobCategory, blockPos);
    }

    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos) {
        return this.generator.findNearestStructure(world, string, blockPos);
    }

    @Override
    public int size() {
        return this.chunksByPos.size();
    }

    @Override
    public void placeStructures(WorldChunk worldChunk, int i, int j) {
    }

    @Override
    public WorldChunk getChunk(BlockPos blockPos) {
        return this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }
}

