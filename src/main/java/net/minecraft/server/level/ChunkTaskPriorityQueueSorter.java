package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.util.Unit;
import net.minecraft.util.thread.ProcessorHandle;
import net.minecraft.util.thread.ProcessorMailbox;
import net.minecraft.util.thread.StrictQueue;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;

public class ChunkTaskPriorityQueueSorter implements ChunkHolder.LevelChangeListener, AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Map<ProcessorHandle<?>, ChunkTaskPriorityQueue<? extends Function<ProcessorHandle<Unit>, ?>>> queues;
    private final Set<ProcessorHandle<?>> sleeping;
    private final ProcessorMailbox<StrictQueue.IntRunnable> mailbox;

    public ChunkTaskPriorityQueueSorter(List<ProcessorHandle<?>> list, Executor task, int maxTasks) {
        this.queues = list.stream()
            .collect(Collectors.toMap(Function.identity(), processorHandle -> new ChunkTaskPriorityQueue<>(processorHandle.name() + "_queue", maxTasks)));
        this.sleeping = Sets.newHashSet(list);
        this.mailbox = new ProcessorMailbox<>(new StrictQueue.FixedPriorityQueue(4), task, "sorter");
    }

    public boolean hasWork() {
        return this.mailbox.hasWork() || this.queues.values().stream().anyMatch(ChunkTaskPriorityQueue::hasWork);
    }

    public static <T> ChunkTaskPriorityQueueSorter.Message<T> message(Function<ProcessorHandle<Unit>, T> task, long pos, IntSupplier level) {
        return new ChunkTaskPriorityQueueSorter.Message<>(task, pos, level);
    }

    public static ChunkTaskPriorityQueueSorter.Message<Runnable> message(Runnable task, long pos, IntSupplier level) {
        return new ChunkTaskPriorityQueueSorter.Message<>(processorHandle -> () -> {
            task.run();
            processorHandle.tell(Unit.INSTANCE);
        }, pos, level);
    }

    public static ChunkTaskPriorityQueueSorter.Message<Runnable> message(ChunkHolder chunkHolder, Runnable task) {
        return message(task, chunkHolder.getPos().toLong(), chunkHolder::getQueueLevel);
    }

    public static <T> ChunkTaskPriorityQueueSorter.Message<T> message(ChunkHolder chunkHolder, Function<ProcessorHandle<Unit>, T> task) {
        return message(task, chunkHolder.getPos().toLong(), chunkHolder::getQueueLevel);
    }

    public static ChunkTaskPriorityQueueSorter.Release release(Runnable task, long pos, boolean clearQueue) {
        return new ChunkTaskPriorityQueueSorter.Release(task, pos, clearQueue);
    }

    public <T> ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<T>> getProcessor(ProcessorHandle<T> processorHandle, boolean bl) {
        return this.mailbox
            .<ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<T>>>ask(
                processorHandle2 -> new StrictQueue.IntRunnable(
                    0,
                    () -> {
                        this.getQueue(processorHandle);
                        processorHandle2.tell(
                            ProcessorHandle.of(
                                "chunk priority sorter around " + processorHandle.name(),
                                message -> this.submit(processorHandle, message.task, message.pos, message.level, bl)
                            )
                        );
                    }
                )
            )
            .join();
    }

    public ProcessorHandle<ChunkTaskPriorityQueueSorter.Release> getReleaseProcessor(ProcessorHandle<Runnable> processorHandle) {
        return this.mailbox
            .<ProcessorHandle<ChunkTaskPriorityQueueSorter.Release>>ask(
                processorHandle2 -> new StrictQueue.IntRunnable(
                    0,
                    () -> processorHandle2.tell(
                        ProcessorHandle.of(
                            "chunk priority sorter around " + processorHandle.name(),
                            release -> this.release(processorHandle, release.pos, release.task, release.clearQueue)
                        )
                    )
                )
            )
            .join();
    }

    @Override
    public void onLevelChange(ChunkPos chunkPos, IntSupplier intSupplier, int i, IntConsumer intConsumer) {
        this.mailbox.tell(new StrictQueue.IntRunnable(0, () -> {
            int j = intSupplier.getAsInt();
            this.queues.values().forEach(chunkTaskPriorityQueue -> chunkTaskPriorityQueue.resortChunkTasks(j, chunkPos, i));
            intConsumer.accept(i);
        }));
    }

    private <T> void release(ProcessorHandle<T> processorHandle, long chunkPos, Runnable runnable, boolean fullClear) {
        this.mailbox.tell(new StrictQueue.IntRunnable(1, () -> {
            ChunkTaskPriorityQueue<Function<ProcessorHandle<Unit>, T>> chunkTaskPriorityQueue = this.getQueue(processorHandle);
            chunkTaskPriorityQueue.release(chunkPos, fullClear);
            if (this.sleeping.remove(processorHandle)) {
                this.pollTask(chunkTaskPriorityQueue, processorHandle);
            }

            runnable.run();
        }));
    }

    private <T> void submit(ProcessorHandle<T> processorHandle, Function<ProcessorHandle<Unit>, T> task, long chunkPos, IntSupplier intSupplier, boolean bl) {
        this.mailbox.tell(new StrictQueue.IntRunnable(2, () -> {
            ChunkTaskPriorityQueue<Function<ProcessorHandle<Unit>, T>> chunkTaskPriorityQueue = this.getQueue(processorHandle);
            int i = intSupplier.getAsInt();
            chunkTaskPriorityQueue.submit(Optional.of(task), chunkPos, i);
            if (bl) {
                chunkTaskPriorityQueue.submit(Optional.empty(), chunkPos, i);
            }

            if (this.sleeping.remove(processorHandle)) {
                this.pollTask(chunkTaskPriorityQueue, processorHandle);
            }
        }));
    }

    private <T> void pollTask(ChunkTaskPriorityQueue<Function<ProcessorHandle<Unit>, T>> chunkTaskPriorityQueue, ProcessorHandle<T> processorHandle) {
        this.mailbox.tell(new StrictQueue.IntRunnable(3, () -> {
            Stream<Either<Function<ProcessorHandle<Unit>, T>, Runnable>> stream = chunkTaskPriorityQueue.pop();
            if (stream == null) {
                this.sleeping.add(processorHandle);
            } else {
                CompletableFuture.allOf(stream.map(either -> either.map(processorHandle::ask, runnable -> {
                    runnable.run();
                    return CompletableFuture.completedFuture(Unit.INSTANCE);
                })).toArray(CompletableFuture[]::new)).thenAccept(void_ -> this.pollTask(chunkTaskPriorityQueue, processorHandle));
            }
        }));
    }

    private <T> ChunkTaskPriorityQueue<Function<ProcessorHandle<Unit>, T>> getQueue(ProcessorHandle<T> processorHandle) {
        ChunkTaskPriorityQueue<? extends Function<ProcessorHandle<Unit>, ?>> chunkTaskPriorityQueue = this.queues.get(processorHandle);
        if (chunkTaskPriorityQueue == null) {
            throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException("No queue for: " + processorHandle));
        } else {
            return (ChunkTaskPriorityQueue<Function<ProcessorHandle<Unit>, T>>)chunkTaskPriorityQueue;
        }
    }

    @VisibleForTesting
    public String getDebugStatus() {
        return this.queues
                .entrySet()
                .stream()
                .map(
                    entry -> entry.getKey().name()
                        + "=["
                        + entry.getValue().getAcquired().stream().map(long_ -> long_ + ":" + new ChunkPos(long_)).collect(Collectors.joining(","))
                        + "]"
                )
                .collect(Collectors.joining(","))
            + ", s="
            + this.sleeping.size();
    }

    @Override
    public void close() {
        this.queues.keySet().forEach(ProcessorHandle::close);
    }

    public static final class Message<T> {
        final Function<ProcessorHandle<Unit>, T> task;
        final long pos;
        final IntSupplier level;

        Message(Function<ProcessorHandle<Unit>, T> task, long pos, IntSupplier level) {
            this.task = task;
            this.pos = pos;
            this.level = level;
        }
    }

    public static final class Release {
        final Runnable task;
        final long pos;
        final boolean clearQueue;

        Release(Runnable task, long pos, boolean clearQueue) {
            this.task = task;
            this.pos = pos;
            this.clearQueue = clearQueue;
        }
    }
}

