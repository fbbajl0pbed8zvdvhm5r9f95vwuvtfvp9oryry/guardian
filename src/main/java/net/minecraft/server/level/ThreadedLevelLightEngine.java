package net.minecraft.server.level;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntSupplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.thread.ProcessorHandle;
import net.minecraft.util.thread.ProcessorMailbox;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.slf4j.Logger;

public class ThreadedLevelLightEngine extends LevelLightEngine implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ProcessorMailbox<Runnable> taskMailbox;
    private final ObjectList<Pair<ThreadedLevelLightEngine.TaskType, Runnable>> lightTasks = new ObjectArrayList<>();
    private final ChunkMap chunkMap;
    private final ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> sorterMailbox;
    private volatile int taskPerBatch = 5;
    private final AtomicBoolean scheduled = new AtomicBoolean();

    public ThreadedLevelLightEngine(
        LightChunkGetter lightChunk,
        ChunkMap chunkMap,
        boolean skyLight,
        ProcessorMailbox<Runnable> taskMailbox,
        ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> sorterMailbox
    ) {
        super(lightChunk, true, skyLight);
        this.chunkMap = chunkMap;
        this.sorterMailbox = sorterMailbox;
        this.taskMailbox = taskMailbox;
    }

    @Override
    public void close() {
    }

    @Override
    public int runUpdates(int pos, boolean isQueueEmpty, boolean updateBlockLight) {
        throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("Ran automatically on a different thread!"));
    }

    @Override
    public void onBlockEmissionIncrease(BlockPos pos, int emissionLevel) {
        throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("Ran automatically on a different thread!"));
    }

    @Override
    public void checkBlock(BlockPos pos) {
        BlockPos blockPos = pos.immutable();
        this.addTask(
            SectionPos.blockToSectionCoord(pos.getX()),
            SectionPos.blockToSectionCoord(pos.getZ()),
            ThreadedLevelLightEngine.TaskType.POST_UPDATE,
            Util.name(() -> super.checkBlock(blockPos), () -> "checkBlock " + blockPos)
        );
    }

    protected void updateChunkStatus(ChunkPos chunkPos) {
        this.addTask(chunkPos.x, chunkPos.z, () -> 0, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            super.retainData(chunkPos, false);
            super.enableLightSources(chunkPos, false);

            for (int i = this.getMinLightSection(); i < this.getMaxLightSection(); i++) {
                super.queueSectionData(LightLayer.BLOCK, SectionPos.of(chunkPos, i), null, true);
                super.queueSectionData(LightLayer.SKY, SectionPos.of(chunkPos, i), null, true);
            }

            for (int j = this.levelHeightAccessor.getMinSection(); j < this.levelHeightAccessor.getMaxSection(); j++) {
                super.updateSectionStatus(SectionPos.of(chunkPos, j), true);
            }
        }, () -> "updateChunkStatus " + chunkPos + " true"));
    }

    @Override
    public void updateSectionStatus(SectionPos pos, boolean isEmpty) {
        this.addTask(
            pos.x(),
            pos.z(),
            () -> 0,
            ThreadedLevelLightEngine.TaskType.PRE_UPDATE,
            Util.name(() -> super.updateSectionStatus(pos, isEmpty), () -> "updateSectionStatus " + pos + " " + isEmpty)
        );
    }

    @Override
    public void enableLightSources(ChunkPos chunkPos, boolean isQueueEmpty) {
        this.addTask(
            chunkPos.x,
            chunkPos.z,
            ThreadedLevelLightEngine.TaskType.PRE_UPDATE,
            Util.name(() -> super.enableLightSources(chunkPos, isQueueEmpty), () -> "enableLight " + chunkPos + " " + isQueueEmpty)
        );
    }

    @Override
    public void queueSectionData(LightLayer type, SectionPos pos, @Nullable DataLayer array, boolean isQueueEmpty) {
        this.addTask(
            pos.x(),
            pos.z(),
            () -> 0,
            ThreadedLevelLightEngine.TaskType.PRE_UPDATE,
            Util.name(() -> super.queueSectionData(type, pos, array, isQueueEmpty), () -> "queueData " + pos)
        );
    }

    private void addTask(int chunkX, int chunkZ, ThreadedLevelLightEngine.TaskType taskType, Runnable runnable) {
        this.addTask(chunkX, chunkZ, this.chunkMap.getChunkQueueLevel(ChunkPos.asLong(chunkX, chunkZ)), taskType, runnable);
    }

    private void addTask(int chunkX, int chunkZ, IntSupplier intSupplier, ThreadedLevelLightEngine.TaskType taskType, Runnable runnable) {
        this.sorterMailbox.tell(ChunkTaskPriorityQueueSorter.message(() -> {
            this.lightTasks.add(Pair.of(taskType, runnable));
            if (this.lightTasks.size() >= this.taskPerBatch) {
                this.runUpdate();
            }
        }, ChunkPos.asLong(chunkX, chunkZ), intSupplier));
    }

    @Override
    public void retainData(ChunkPos pos, boolean retain) {
        this.addTask(
            pos.x, pos.z, () -> 0, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> super.retainData(pos, retain), () -> "retainData " + pos)
        );
    }

    public CompletableFuture<ChunkAccess> retainData(ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        return CompletableFuture.supplyAsync(Util.name(() -> {
            super.retainData(chunkPos, true);
            return chunk;
        }, () -> "retainData: " + chunkPos), runnable -> this.addTask(chunkPos.x, chunkPos.z, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, runnable));
    }

    public CompletableFuture<ChunkAccess> lightChunk(ChunkAccess chunk, boolean bl) {
        ChunkPos chunkPos = chunk.getPos();
        chunk.setLightCorrect(false);
        this.addTask(chunkPos.x, chunkPos.z, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            LevelChunkSection[] levelChunkSections = chunk.getSections();

            for (int i = 0; i < chunk.getSectionsCount(); i++) {
                LevelChunkSection levelChunkSection = levelChunkSections[i];
                if (!levelChunkSection.hasOnlyAir()) {
                    int j = this.levelHeightAccessor.getSectionYFromSectionIndex(i);
                    super.updateSectionStatus(SectionPos.of(chunkPos, j), false);
                }
            }

            super.enableLightSources(chunkPos, true);
            if (!bl) {
                chunk.getLights().forEach(blockPos -> super.onBlockEmissionIncrease(blockPos, chunk.getLightEmission(blockPos)));
            }
        }, () -> "lightChunk " + chunkPos + " " + bl));
        return CompletableFuture.supplyAsync(() -> {
            chunk.setLightCorrect(true);
            super.retainData(chunkPos, false);
            this.chunkMap.releaseLightTicket(chunkPos);
            return chunk;
        }, runnable -> this.addTask(chunkPos.x, chunkPos.z, ThreadedLevelLightEngine.TaskType.POST_UPDATE, runnable));
    }

    public void tryScheduleUpdate() {
        if ((!this.lightTasks.isEmpty() || super.hasLightWork()) && this.scheduled.compareAndSet(false, true)) {
            this.taskMailbox.tell(() -> {
                this.runUpdate();
                this.scheduled.set(false);
            });
        }
    }

    private void runUpdate() {
        int i = Math.min(this.lightTasks.size(), this.taskPerBatch);
        ObjectListIterator<Pair<ThreadedLevelLightEngine.TaskType, Runnable>> objectListIterator = this.lightTasks.iterator();

        int j;
        for (j = 0; objectListIterator.hasNext() && j < i; j++) {
            Pair<ThreadedLevelLightEngine.TaskType, Runnable> pair = objectListIterator.next();
            if (pair.getFirst() == ThreadedLevelLightEngine.TaskType.PRE_UPDATE) {
                pair.getSecond().run();
            }
        }

        objectListIterator.back(j);
        super.runUpdates(Integer.MAX_VALUE, true, true);

        for (int var5 = 0; objectListIterator.hasNext() && var5 < i; var5++) {
            Pair<ThreadedLevelLightEngine.TaskType, Runnable> pair2 = objectListIterator.next();
            if (pair2.getFirst() == ThreadedLevelLightEngine.TaskType.POST_UPDATE) {
                pair2.getSecond().run();
            }

            objectListIterator.remove();
        }
    }

    public void setTaskPerBatch(int taskPerBatch) {
        this.taskPerBatch = taskPerBatch;
    }

    enum TaskType {
        PRE_UPDATE,
        POST_UPDATE;
    }
}

