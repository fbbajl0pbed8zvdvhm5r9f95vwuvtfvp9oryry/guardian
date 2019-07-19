package net.minecraft.util.thread;

import com.google.common.collect.Queues;
import java.util.Collection;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nullable;

public interface TaskQueue<T, F> {
    @Nullable
    F poll();

    boolean add(T message);

    boolean isEmpty();

    final class PrioritizedMessage implements Runnable {
        private final int priority;
        private final Runnable runnable;

        public PrioritizedMessage(int priority, Runnable runnable) {
            this.priority = priority;
            this.runnable = runnable;
        }

        @Override
        public void run() {
            this.runnable.run();
        }

        public int getPriority() {
            return this.priority;
        }
    }

    final class PrioritizedQueueMailbox implements TaskQueue<TaskQueue.PrioritizedMessage, Runnable> {
        private final List<Queue<Runnable>> queues;

        public PrioritizedQueueMailbox(int priorityCount) {
            this.queues = IntStream.range(0, priorityCount).mapToObj(i -> Queues.newConcurrentLinkedQueue()).collect(Collectors.toList());
        }

        @Nullable
        public Runnable poll() {
            for (Queue<Runnable> queue : this.queues) {
                Runnable runnable = queue.poll();
                if (runnable != null) {
                    return runnable;
                }
            }

            return null;
        }

        public boolean add(TaskQueue.PrioritizedMessage prioritizedMessage) {
            int i = prioritizedMessage.getPriority();
            this.queues.get(i).add(prioritizedMessage);
            return true;
        }

        @Override
        public boolean isEmpty() {
            return this.queues.stream().allMatch(Collection::isEmpty);
        }
    }

    final class QueueMailbox<T> implements TaskQueue<T, T> {
        private final Queue<T> queue;

        public QueueMailbox(Queue<T> queue) {
            this.queue = queue;
        }

        @Nullable
        @Override
        public T poll() {
            return this.queue.poll();
        }

        @Override
        public boolean add(T message) {
            return this.queue.add(message);
        }

        @Override
        public boolean isEmpty() {
            return this.queue.isEmpty();
        }
    }
}

