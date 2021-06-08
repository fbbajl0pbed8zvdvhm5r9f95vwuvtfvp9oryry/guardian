package net.minecraft.util.thread;

import com.google.common.collect.Queues;
import java.util.Collection;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nullable;

public interface StrictQueue<T, F> {
    @Nullable
    F pop();

    boolean push(T value);

    boolean isEmpty();

    int size();

    final class FixedPriorityQueue implements StrictQueue<StrictQueue.IntRunnable, Runnable> {
        private final List<Queue<Runnable>> queueList;

        public FixedPriorityQueue(int i) {
            this.queueList = IntStream.range(0, i).mapToObj(ix -> Queues.newConcurrentLinkedQueue()).collect(Collectors.toList());
        }

        @Nullable
        public Runnable pop() {
            for (Queue<Runnable> queue : this.queueList) {
                Runnable runnable = queue.poll();
                if (runnable != null) {
                    return runnable;
                }
            }

            return null;
        }

        public boolean push(StrictQueue.IntRunnable value) {
            int i = value.getPriority();
            this.queueList.get(i).add(value);
            return true;
        }

        @Override
        public boolean isEmpty() {
            return this.queueList.stream().allMatch(Collection::isEmpty);
        }

        @Override
        public int size() {
            int i = 0;

            for (Queue<Runnable> queue : this.queueList) {
                i += queue.size();
            }

            return i;
        }
    }

    final class IntRunnable implements Runnable {
        private final int priority;
        private final Runnable task;

        public IntRunnable(int i, Runnable runnable) {
            this.priority = i;
            this.task = runnable;
        }

        @Override
        public void run() {
            this.task.run();
        }

        public int getPriority() {
            return this.priority;
        }
    }

    final class QueueStrictQueue<T> implements StrictQueue<T, T> {
        private final Queue<T> queue;

        public QueueStrictQueue(Queue<T> queue) {
            this.queue = queue;
        }

        @Nullable
        @Override
        public T pop() {
            return this.queue.poll();
        }

        @Override
        public boolean push(T value) {
            return this.queue.add(value);
        }

        @Override
        public boolean isEmpty() {
            return this.queue.isEmpty();
        }

        @Override
        public int size() {
            return this.queue.size();
        }
    }
}

