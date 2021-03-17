package net.minecraft.util.thread;

import com.google.common.collect.Queues;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface StrictQueue<T, F> {
    @Nullable
    F pop();

    boolean push(T var1);

    boolean isEmpty();

    @Environment(EnvType.CLIENT)
    int size();

    public static final class FixedPriorityQueue implements StrictQueue<IntRunnable, Runnable> {
        private final List<Queue<Runnable>> queueList;

        public FixedPriorityQueue(int i) {
            this.queueList = (List)IntStream.range(0, i).mapToObj((ix) -> {
                return Queues.newConcurrentLinkedQueue();
            }).collect(Collectors.toList());
        }

        @Nullable
        public Runnable pop() {
            Iterator var1 = this.queueList.iterator();

            Runnable runnable;
            do {
                if (!var1.hasNext()) {
                    return null;
                }

                Queue<Runnable> queue = (Queue)var1.next();
                runnable = (Runnable)queue.poll();
            } while(runnable == null);

            return runnable;
        }

        public boolean push(IntRunnable intRunnable) {
            int i = intRunnable.getPriority();
            ((Queue)this.queueList.get(i)).add(intRunnable);
            return true;
        }

        public boolean isEmpty() {
            return this.queueList.stream().allMatch(Collection::isEmpty);
        }

        @Environment(EnvType.CLIENT)
        public int size() {
            int i = 0;

            Queue queue;
            for(Iterator var2 = this.queueList.iterator(); var2.hasNext(); i += queue.size()) {
                queue = (Queue)var2.next();
            }

            return i;
        }
    }

    public static final class IntRunnable implements Runnable {
        private final int priority;
        private final Runnable task;

        public IntRunnable(int i, Runnable runnable) {
            this.priority = i;
            this.task = runnable;
        }

        public void run() {
            this.task.run();
        }

        public int getPriority() {
            return this.priority;
        }
    }

    public static final class QueueStrictQueue<T> implements StrictQueue<T, T> {
        private final Queue<T> queue;

        public QueueStrictQueue(Queue<T> queue) {
            this.queue = queue;
        }

        @Nullable
        public T pop() {
            return this.queue.poll();
        }

        public boolean push(T object) {
            return this.queue.add(object);
        }

        public boolean isEmpty() {
            return this.queue.isEmpty();
        }

        @Environment(EnvType.CLIENT)
        public int size() {
            return this.queue.size();
        }
    }
}

