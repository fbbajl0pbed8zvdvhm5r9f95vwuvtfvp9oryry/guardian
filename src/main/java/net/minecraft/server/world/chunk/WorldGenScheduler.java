package net.minecraft.server.world.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.Long2ObjectCache;
import net.minecraft.util.Scheduler;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldGenScheduler extends Scheduler<ChunkPos, ChunkStatus, ChunkAccess> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final World world;
    private final ChunkGenerator<?> generator;
    private final ChunkStorage storage;
    private final BlockableEventLoop runner;
    private final Long2ObjectMap<Scheduler<ChunkPos, ChunkStatus, ChunkAccess>.a> chunkTasks = Long2ObjectMaps.synchronize(
        new Long2ObjectCache<Scheduler<ChunkPos, ChunkStatus, ChunkAccess>.a>(8192, 5000) {
            protected boolean expires(Scheduler.Tasks tasks) {
                ChunkAccess chunkAccess = (ChunkAccess)tasks.getResult();
                return !chunkAccess.hasRunningWorldGenTasks() && !chunkAccess.isDirty();
            }
        }
    );

    public WorldGenScheduler(int i, World world, ChunkGenerator<?> chunkGenerator, ChunkStorage chunkStorage, BlockableEventLoop blockableEventLoop) {
        super("WorldGen", i, ChunkStatus.FINALIZED, () -> new EnumMap<>(ChunkStatus.class), () -> new EnumMap<>(ChunkStatus.class));
        this.world = world;
        this.generator = chunkGenerator;
        this.storage = chunkStorage;
        this.runner = blockableEventLoop;
    }

    protected Scheduler.Tasks getTasks(ChunkPos chunkPos) {
        return (Scheduler.Tasks)this.chunkTasks.computeIfAbsent(chunkPos.toLong(), long_ -> {
            ChunkAccess chunkAccess = this.loadProtoChunk(chunkPos.x, chunkPos.z);
            if (chunkAccess != null) {
                chunkAccess.setLastSaveTime(this.world.getTime());
                return new Scheduler.Tasks(chunkPos, chunkAccess, chunkAccess.getStatus());
            } else {
                return new Scheduler.Tasks(chunkPos, new ProtoChunk(chunkPos, UpgradeData.EMPTY), ChunkStatus.EMPTY);
            }
        });
    }

    protected ChunkAccess runTask(ChunkPos chunkPos, ChunkStatus chunkStatus, Map<ChunkPos, ChunkAccess> map) {
        return chunkStatus.run(this.world, this.generator, map, chunkPos.x, chunkPos.z);
    }

    @Nullable
    private ChunkAccess loadProtoChunk(int i, int j) {
        try {
            return this.storage.loadProtoChunk(this.world, i, j, chunkAccess -> {});
        } catch (Exception exception) {
            LOGGER.error("Couldn't load protochunk", exception);
            return null;
        }
    }

    protected Scheduler.Tasks retain(ChunkPos chunkPos, Scheduler.Tasks tasks) {
        ((ChunkAccess)tasks.getResult()).addRunningWorldGenTasks(1);
        return tasks;
    }

    protected void release(ChunkPos chunkPos, Scheduler.Tasks tasks) {
        ((ChunkAccess)tasks.getResult()).addRunningWorldGenTasks(-1);
    }

    public void tick() {
        this.chunkTasks.values().forEach(tasks -> {
            ChunkAccess chunkAccess = (ChunkAccess)tasks.getResult();
            if (chunkAccess.isDirty() && chunkAccess.getStatus().getChunkType() == ChunkStatus.ChunkType.PROTO_CHUNK) {
                try {
                    chunkAccess.setLastSaveTime(this.world.getTime());
                    this.storage.saveChunk(this.world, chunkAccess);
                    chunkAccess.setDirty(false);
                } catch (IOException iOException) {
                    LOGGER.error("Couldn't save chunk", iOException);
                } catch (SessionLockException sessionLockException) {
                    LOGGER.error("Couldn't save chunk; already in use by another instance of Minecraft?", sessionLockException);
                }
            }
        });
    }
}

