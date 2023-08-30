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
    public static final int DEFAULT_BATCH_SIZE = 1000;
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ProcessorMailbox<Runnable> taskMailbox;
    private final ObjectList<Pair<TaskType, Runnable>> lightTasks = new ObjectArrayList();
    private final ChunkMap chunkMap;
    private final ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> sorterMailbox;
    private final int taskPerBatch = 1000;
    private final AtomicBoolean scheduled = new AtomicBoolean();

    public ThreadedLevelLightEngine(LightChunkGetter lightChunkGetter, ChunkMap chunkMap, boolean bl, ProcessorMailbox<Runnable> processorMailbox, ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> processorHandle) {
        super(lightChunkGetter, true, bl);
        this.chunkMap = chunkMap;
        this.sorterMailbox = processorHandle;
        this.taskMailbox = processorMailbox;
    }

    public void close() {
    }

    public int runLightUpdates() {
        throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("Ran automatically on a different thread!"));
    }

    public void checkBlock(BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.immutable();
        this.addTask(SectionPos.blockToSectionCoord(blockPos.getX()), SectionPos.blockToSectionCoord(blockPos.getZ()), ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            super.checkBlock(blockPos2);
        }, () -> {
            return "checkBlock " + blockPos2;
        }));
    }

    protected void updateChunkStatus(ChunkPos chunkPos) {
        this.addTask(chunkPos.x, chunkPos.z, () -> {
            return 0;
        }, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            super.retainData(chunkPos, false);
            super.setLightEnabled(chunkPos, false);

            int j;
            for(j = this.getMinLightSection(); j < this.getMaxLightSection(); ++j) {
                super.queueSectionData(LightLayer.BLOCK, SectionPos.of(chunkPos, j), (DataLayer)null);
                super.queueSectionData(LightLayer.SKY, SectionPos.of(chunkPos, j), (DataLayer)null);
            }

            for(j = this.levelHeightAccessor.getMinSection(); j < this.levelHeightAccessor.getMaxSection(); ++j) {
                super.updateSectionStatus(SectionPos.of(chunkPos, j), true);
            }

        }, () -> {
            return "updateChunkStatus " + chunkPos + " true";
        }));
    }

    public void updateSectionStatus(SectionPos sectionPos, boolean bl) {
        this.addTask(sectionPos.x(), sectionPos.z(), () -> {
            return 0;
        }, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            super.updateSectionStatus(sectionPos, bl);
        }, () -> {
            return "updateSectionStatus " + sectionPos + " " + bl;
        }));
    }

    public void propagateLightSources(ChunkPos chunkPos) {
        this.addTask(chunkPos.x, chunkPos.z, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            super.propagateLightSources(chunkPos);
        }, () -> {
            return "propagateLight " + chunkPos;
        }));
    }

    public void setLightEnabled(ChunkPos chunkPos, boolean bl) {
        this.addTask(chunkPos.x, chunkPos.z, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            super.setLightEnabled(chunkPos, bl);
        }, () -> {
            return "enableLight " + chunkPos + " " + bl;
        }));
    }

    public void queueSectionData(LightLayer lightLayer, SectionPos sectionPos, @Nullable DataLayer dataLayer) {
        this.addTask(sectionPos.x(), sectionPos.z(), () -> {
            return 0;
        }, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            super.queueSectionData(lightLayer, sectionPos, dataLayer);
        }, () -> {
            return "queueData " + sectionPos;
        }));
    }

    private void addTask(int i, int j, TaskType taskType, Runnable runnable) {
        this.addTask(i, j, this.chunkMap.getChunkQueueLevel(ChunkPos.asLong(i, j)), taskType, runnable);
    }

    private void addTask(int i, int j, IntSupplier intSupplier, TaskType taskType, Runnable runnable) {
        this.sorterMailbox.tell(ChunkTaskPriorityQueueSorter.message(() -> {
            this.lightTasks.add(Pair.of(taskType, runnable));
            if (this.lightTasks.size() >= 1000) {
                this.runUpdate();
            }

        }, ChunkPos.asLong(i, j), intSupplier));
    }

    public void retainData(ChunkPos chunkPos, boolean bl) {
        this.addTask(chunkPos.x, chunkPos.z, () -> {
            return 0;
        }, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            super.retainData(chunkPos, bl);
        }, () -> {
            return "retainData " + chunkPos;
        }));
    }

    public CompletableFuture<ChunkAccess> initializeLight(ChunkAccess chunkAccess, boolean bl) {
        ChunkPos chunkPos = chunkAccess.getPos();
        this.addTask(chunkPos.x, chunkPos.z, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            LevelChunkSection[] levelChunkSections = chunkAccess.getSections();

            for(int i = 0; i < chunkAccess.getSectionsCount(); ++i) {
                LevelChunkSection levelChunkSection = levelChunkSections[i];
                if (!levelChunkSection.hasOnlyAir()) {
                    int j = this.levelHeightAccessor.getSectionYFromSectionIndex(i);
                    super.updateSectionStatus(SectionPos.of(chunkPos, j), false);
                }
            }

        }, () -> {
            return "initializeLight: " + chunkPos;
        }));
        return CompletableFuture.supplyAsync(() -> {
            super.setLightEnabled(chunkPos, bl);
            super.retainData(chunkPos, false);
            return chunkAccess;
        }, (runnable) -> {
            this.addTask(chunkPos.x, chunkPos.z, ThreadedLevelLightEngine.TaskType.POST_UPDATE, runnable);
        });
    }

    public CompletableFuture<ChunkAccess> lightChunk(ChunkAccess chunkAccess, boolean bl) {
        ChunkPos chunkPos = chunkAccess.getPos();
        chunkAccess.setLightCorrect(false);
        this.addTask(chunkPos.x, chunkPos.z, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
            if (!bl) {
                super.propagateLightSources(chunkPos);
            }

        }, () -> {
            return "lightChunk " + chunkPos + " " + bl;
        }));
        return CompletableFuture.supplyAsync(() -> {
            chunkAccess.setLightCorrect(true);
            this.chunkMap.releaseLightTicket(chunkPos);
            return chunkAccess;
        }, (runnable) -> {
            this.addTask(chunkPos.x, chunkPos.z, ThreadedLevelLightEngine.TaskType.POST_UPDATE, runnable);
        });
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
        int i = Math.min(this.lightTasks.size(), 1000);
        ObjectListIterator<Pair<TaskType, Runnable>> objectListIterator = this.lightTasks.iterator();

        int j;
        Pair pair2;
        for(j = 0; objectListIterator.hasNext() && j < i; ++j) {
            pair2 = (Pair)objectListIterator.next();
            if (pair2.getFirst() == ThreadedLevelLightEngine.TaskType.PRE_UPDATE) {
                ((Runnable)pair2.getSecond()).run();
            }
        }

        objectListIterator.back(j);
        super.runLightUpdates();

        for(j = 0; objectListIterator.hasNext() && j < i; ++j) {
            pair2 = (Pair)objectListIterator.next();
            if (pair2.getFirst() == ThreadedLevelLightEngine.TaskType.POST_UPDATE) {
                ((Runnable)pair2.getSecond()).run();
            }

            objectListIterator.remove();
        }

    }

    public CompletableFuture<?> waitForPendingTasks(int i, int j) {
        return CompletableFuture.runAsync(() -> {
        }, (runnable) -> {
            this.addTask(i, j, ThreadedLevelLightEngine.TaskType.POST_UPDATE, runnable);
        });
    }

    static enum TaskType {
        PRE_UPDATE,
        POST_UPDATE;
    }
}

