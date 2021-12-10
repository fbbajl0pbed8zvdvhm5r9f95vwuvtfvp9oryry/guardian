package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.DataFixer;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.thread.ProcessorMailbox;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.entity.ChunkEntities;
import net.minecraft.world.level.entity.EntityPersistentStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityStorage implements EntityPersistentStorage<Entity> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String ENTITIES_TAG = "Entities";
    private static final String POSITION_TAG = "Position";
    private final ServerLevel level;
    private final IOWorker worker;
    private final LongSet emptyChunks = new LongOpenHashSet();
    private final ProcessorMailbox<Runnable> entityDeserializerQueue;
    protected final DataFixer fixerUpper;

    public EntityStorage(ServerLevel level, Path folder, DataFixer fixerUpper, boolean sync, Executor mainThreadExecutor) {
        this.level = level;
        this.fixerUpper = fixerUpper;
        this.entityDeserializerQueue = ProcessorMailbox.create(mainThreadExecutor, "entity-deserializer");
        this.worker = new IOWorker(folder, sync, "entities");
    }

    @Override
    public CompletableFuture<ChunkEntities<Entity>> loadEntities(ChunkPos pos) {
        return this.emptyChunks.contains(pos.toLong())
            ? CompletableFuture.completedFuture(emptyChunk(pos))
            : this.worker.loadAsync(pos).thenApplyAsync(compoundTag -> {
                if (compoundTag == null) {
                    this.emptyChunks.add(pos.toLong());
                    return emptyChunk(pos);
                }

                try {
                    ChunkPos chunkPos2 = readChunkPos(compoundTag);
                    if (!Objects.equals(pos, chunkPos2)) {
                        LOGGER.error("Chunk file at {} is in the wrong location. (Expected {}, got {})", pos, pos, chunkPos2);
                    }
                } catch (Exception exception) {
                    LOGGER.warn("Failed to parse chunk {} position info", pos, exception);
                }

                CompoundTag compoundTag2 = this.upgradeChunkTag(compoundTag);
                ListTag listTag = compoundTag2.getList("Entities", 10);
                List<Entity> list = EntityType.loadEntitiesRecursive(listTag, this.level).collect(ImmutableList.toImmutableList());
                return new ChunkEntities<>(pos, list);
            }, this.entityDeserializerQueue::tell);
    }

    private static ChunkPos readChunkPos(CompoundTag tag) {
        int[] is = tag.getIntArray("Position");
        return new ChunkPos(is[0], is[1]);
    }

    private static void writeChunkPos(CompoundTag tag, ChunkPos pos) {
        tag.put("Position", new IntArrayTag(new int[]{pos.x, pos.z}));
    }

    private static ChunkEntities<Entity> emptyChunk(ChunkPos pos) {
        return new ChunkEntities<>(pos, ImmutableList.of());
    }

    @Override
    public void storeEntities(ChunkEntities<Entity> entities) {
        ChunkPos chunkPos = entities.getPos();
        if (entities.isEmpty()) {
            if (this.emptyChunks.add(chunkPos.toLong())) {
                this.worker.store(chunkPos, null);
            }
        } else {
            ListTag listTag = new ListTag();
            entities.getEntities().forEach(entity -> {
                CompoundTag compoundTagx = new CompoundTag();
                if (entity.save(compoundTagx)) {
                    listTag.add(compoundTagx);
                }
            });
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
            compoundTag.put("Entities", listTag);
            writeChunkPos(compoundTag, chunkPos);
            this.worker.store(chunkPos, compoundTag).exceptionally(throwable -> {
                LOGGER.error("Failed to store chunk {}", chunkPos, throwable);
                return null;
            });
            this.emptyChunks.remove(chunkPos.toLong());
        }
    }

    @Override
    public void flush(boolean bl) {
        this.worker.synchronize(bl).join();
        this.entityDeserializerQueue.runAll();
    }

    private CompoundTag upgradeChunkTag(CompoundTag tag) {
        int i = getVersion(tag);
        return NbtUtils.update(this.fixerUpper, DataFixTypes.ENTITY_CHUNK, tag, i);
    }

    public static int getVersion(CompoundTag tag) {
        return tag.contains("DataVersion", 99) ? tag.getInt("DataVersion") : -1;
    }

    @Override
    public void close() throws IOException {
        this.worker.close();
    }
}

