package net.minecraft.server.world.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.server.world.ServerWorld;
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
    private final Set<Long> chunksToUnload = Sets.newHashSet();
    private final ChunkGenerator generator;
    private final ChunkStorage storage;
    private final Long2ObjectMap<WorldChunk> chunks = new Long2ObjectOpenHashMap<>(8192);
    private final ServerWorld world;

    public ServerChunkCache(ServerWorld serverWorld, ChunkStorage chunkStorage, ChunkGenerator chunkGenerator) {
        this.world = serverWorld;
        this.storage = chunkStorage;
        this.generator = chunkGenerator;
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
    public WorldChunk getGeneratedChunk(int i, int j) {
        WorldChunk worldChunk = this.getLoadedChunk(i, j);
        if (worldChunk == null) {
            worldChunk = this.loadChunkFromStorage(i, j);
            if (worldChunk != null) {
                this.chunks.put(ChunkPos.toLong(i, j), worldChunk);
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

            this.chunks.put(l, worldChunk);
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
        List<WorldChunk> list = Lists.newArrayList(this.chunks.values());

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

    @Nullable
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl) {
        return this.generator.findNearestStructure(world, string, blockPos, bl);
    }

    public boolean isInsideStructure(World world, String string, BlockPos blockPos) {
        return this.generator.isInsideStructure(world, string, blockPos);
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

