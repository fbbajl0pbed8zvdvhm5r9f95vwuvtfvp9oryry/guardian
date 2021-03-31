package net.minecraft.test;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.class_4693$class_6304;

public class TimedTaskRunner {
    private final GameTestState test;
    private final List<TimedTask> tasks = Lists.newArrayList();
    private long tick;

    TimedTaskRunner(GameTestState gameTest) {
        this.test = gameTest;
        this.tick = gameTest.getTick();
    }

    public TimedTaskRunner createAndAdd(Runnable task) {
        this.tasks.add(TimedTask.create(task));
        return this;
    }

    public TimedTaskRunner createAndAdd(long duration, Runnable task) {
        this.tasks.add(TimedTask.create(duration, task));
        return this;
    }

    public TimedTaskRunner method_36076(int i) {
        return this.method_36077(i, () -> {});
    }

    public TimedTaskRunner method_36085(Runnable task) {
        this.tasks.add(TimedTask.create(() -> this.tryRun(task)));
        return this;
    }

    public TimedTaskRunner method_36077(int i, Runnable task) {
        this.tasks.add(TimedTask.create(() -> {
            if (this.test.getTick() < this.tick + i) {
                throw new GameTestException("Waiting");
            }

            this.tryRun(task);
        }));
        return this;
    }

    public TimedTaskRunner method_36084(int i, Runnable task) {
        this.tasks.add(TimedTask.create(() -> {
            if (this.test.getTick() < this.tick + i) {
                this.tryRun(task);
                throw new GameTestException("Waiting");
            }
        }));
        return this;
    }

    public void method_36075() {
        this.tasks.add(TimedTask.create(this.test::completeIfSuccessful));
    }

    public void method_36080(Supplier<Exception> supplier) {
        this.tasks.add(TimedTask.create(() -> this.test.fail(supplier.get())));
    }

    public class_4693$class_6304 method_36083() {
        class_4693$class_6304 lvt1 = new class_4693$class_6304(this);
        this.tasks.add(TimedTask.create(() -> lvt1.method_36093(this.test.getTick())));
        return lvt1;
    }

    public void runSilently(long tick) {
        try {
            this.runTasks(tick);
        } catch (GameTestException var4) {
        }
    }

    public void runReported(long tick) {
        try {
            this.runTasks(tick);
        } catch (GameTestException gameTestException) {
            this.test.fail(gameTestException);
        }
    }

    private void tryRun(Runnable task) {
        try {
            task.run();
        } catch (GameTestException gameTestException) {
            this.test.fail(gameTestException);
        }
    }

    private void runTasks(long tick) {
        Iterator<TimedTask> iterator = this.tasks.iterator();

        while (iterator.hasNext()) {
            TimedTask timedTask = iterator.next();
            timedTask.task.run();
            iterator.remove();
            long l = tick - this.tick;
            long m = this.tick;
            this.tick = tick;
            if (timedTask.duration != null && timedTask.duration != l) {
                this.test.fail(new GameTestException("Succeeded in invalid tick: expected " + (m + timedTask.duration) + ", but current tick is " + tick));
                break;
            }
        }
    }
}

