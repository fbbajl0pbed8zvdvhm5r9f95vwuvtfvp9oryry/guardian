package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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

    public ChunkTaskPriorityQueueSorter(List<ProcessorHandle<?>> list, Executor executor, int i) {
        this.queues = (Map)list.stream().collect(Collectors.toMap(Function.identity(), (processorHandle) -> {
            return new ChunkTaskPriorityQueue(processorHandle.name() + "_queue", i);
        }));
        this.sleeping = Sets.newHashSet((Iterable)list);
        this.mailbox = new ProcessorMailbox(new StrictQueue.FixedPriorityQueue(4), executor, "sorter");
    }

    public boolean hasWork() {
        return this.mailbox.hasWork() || this.queues.values().stream().anyMatch(ChunkTaskPriorityQueue::hasWork);
    }

    public static <T> Message<T> message(Function<ProcessorHandle<Unit>, T> function, long l, IntSupplier intSupplier) {
        return new Message(function, l, intSupplier);
    }

    public static Message<Runnable> message(Runnable runnable, long l, IntSupplier intSupplier) {
        return new Message((processorHandle) -> {
            return () -> {
                runnable.run();
                processorHandle.tell(Unit.INSTANCE);
            };
        }, l, intSupplier);
    }

    public static Message<Runnable> message(ChunkHolder chunkHolder, Runnable runnable) {
        long var10001 = chunkHolder.getPos().toLong();
        Objects.requireNonNull(chunkHolder);
        return message(runnable, var10001, chunkHolder::getQueueLevel);
    }

    public static <T> Message<T> message(ChunkHolder chunkHolder, Function<ProcessorHandle<Unit>, T> function) {
        long var10001 = chunkHolder.getPos().toLong();
        Objects.requireNonNull(chunkHolder);
        return message(function, var10001, chunkHolder::getQueueLevel);
    }

    public static Release release(Runnable runnable, long l, boolean bl) {
        return new Release(runnable, l, bl);
    }

    public <T> ProcessorHandle<Message<T>> getProcessor(ProcessorHandle<T> processorHandle, boolean bl) {
        return (ProcessorHandle)this.mailbox.ask((processorHandle2) -> {
            return new StrictQueue.IntRunnable(0, () -> {
                this.getQueue(processorHandle);
                processorHandle2.tell(ProcessorHandle.of("chunk priority sorter around " + processorHandle.name(), (message) -> {
                    this.submit(processorHandle, message.task, message.pos, message.level, bl);
                }));
            });
        }).join();
    }

    public ProcessorHandle<Release> getReleaseProcessor(ProcessorHandle<Runnable> processorHandle) {
        return (ProcessorHandle)this.mailbox.ask((processorHandle2) -> {
            return new StrictQueue.IntRunnable(0, () -> {
                processorHandle2.tell(ProcessorHandle.of("chunk priority sorter around " + processorHandle.name(), (release) -> {
                    this.release(processorHandle, release.pos, release.task, release.clearQueue);
                }));
            });
        }).join();
    }

    public void onLevelChange(ChunkPos chunkPos, IntSupplier intSupplier, int i, IntConsumer intConsumer) {
        this.mailbox.tell(new StrictQueue.IntRunnable(0, () -> {
            int j = intSupplier.getAsInt();
            this.queues.values().forEach((chunkTaskPriorityQueue) -> {
                chunkTaskPriorityQueue.resortChunkTasks(j, chunkPos, i);
            });
            intConsumer.accept(i);
        }));
    }

    private <T> void release(ProcessorHandle<T> processorHandle, long l, Runnable runnable, boolean bl) {
        this.mailbox.tell(new StrictQueue.IntRunnable(1, () -> {
            ChunkTaskPriorityQueue<Function<ProcessorHandle<Unit>, T>> chunkTaskPriorityQueue = this.getQueue(processorHandle);
            chunkTaskPriorityQueue.release(l, bl);
            if (this.sleeping.remove(processorHandle)) {
                this.pollTask(chunkTaskPriorityQueue, processorHandle);
            }

            runnable.run();
        }));
    }

    private <T> void submit(ProcessorHandle<T> processorHandle, Function<ProcessorHandle<Unit>, T> function, long l, IntSupplier intSupplier, boolean bl) {
        this.mailbox.tell(new StrictQueue.IntRunnable(2, () -> {
            ChunkTaskPriorityQueue<Function<ProcessorHandle<Unit>, T>> chunkTaskPriorityQueue = this.getQueue(processorHandle);
            int i = intSupplier.getAsInt();
            chunkTaskPriorityQueue.submit(Optional.of(function), l, i);
            if (bl) {
                chunkTaskPriorityQueue.submit(Optional.empty(), l, i);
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
                CompletableFuture.allOf((CompletableFuture[])stream.map((either) -> {
                    Objects.requireNonNull(processorHandle);
                    return (CompletableFuture)either.map(processorHandle::ask, (runnable) -> {
                        runnable.run();
                        return CompletableFuture.completedFuture(Unit.INSTANCE);
                    });
                }).toArray((i) -> {
                    return new CompletableFuture[i];
                })).thenAccept((void_) -> {
                    this.pollTask(chunkTaskPriorityQueue, processorHandle);
                });
            }

        }));
    }

    private <T> ChunkTaskPriorityQueue<Function<ProcessorHandle<Unit>, T>> getQueue(ProcessorHandle<T> processorHandle) {
        ChunkTaskPriorityQueue<? extends Function<ProcessorHandle<Unit>, ?>> chunkTaskPriorityQueue = (ChunkTaskPriorityQueue)this.queues.get(processorHandle);
        if (chunkTaskPriorityQueue == null) {
            throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException("No queue for: " + processorHandle));
        } else {
            return chunkTaskPriorityQueue;
        }
    }

    @VisibleForTesting
    public String getDebugStatus() {
        String var10000 = (String)this.queues.entrySet().stream().map((entry) -> {
            String var10000 = ((ProcessorHandle)entry.getKey()).name();
            return var10000 + "=[" + (String)((ChunkTaskPriorityQueue)entry.getValue()).getAcquired().stream().map((long_) -> {
                return "" + long_ + ":" + new ChunkPos(long_);
            }).collect(Collectors.joining(",")) + "]";
        }).collect(Collectors.joining(","));
        return var10000 + ", s=" + this.sleeping.size();
    }

    public void close() {
        this.queues.keySet().forEach(ProcessorHandle::close);
    }

    public static final class Message<T> {
        final Function<ProcessorHandle<Unit>, T> task;
        final long pos;
        final IntSupplier level;

        Message(Function<ProcessorHandle<Unit>, T> function, long l, IntSupplier intSupplier) {
            this.task = function;
            this.pos = l;
            this.level = intSupplier;
        }
    }

    public static final class Release {
        final Runnable task;
        final long pos;
        final boolean clearQueue;

        Release(Runnable runnable, long l, boolean bl) {
            this.task = runnable;
            this.pos = l;
            this.clearQueue = bl;
        }
    }
}

