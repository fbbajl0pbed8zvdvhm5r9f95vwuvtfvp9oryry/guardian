package net.minecraft.world.chunk.storage.io;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.minecraft.util.UncaughtExceptionLogger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkIo implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ChunkIo INSTANCE = new ChunkIo();
    private final List<ChunkIoTask> tasks = Collections.synchronizedList(Lists.newArrayList());
    private volatile long registered;
    private volatile long completed;
    private volatile boolean waiting;

    private ChunkIo() {
        Thread thread = new Thread(this, "File IO Thread");
        thread.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
        thread.setPriority(1);
        thread.start();
    }

    public static ChunkIo getInstance() {
        return INSTANCE;
    }

    @Override
    public void run() {
        while (true) {
            this.runTasks();
        }
    }

    private void runTasks() {
        for (int i = 0; i < this.tasks.size(); i++) {
            ChunkIoTask chunkIoTask = this.tasks.get(i);
            boolean bl;
            synchronized (chunkIoTask) {
                bl = chunkIoTask.run();
            }

            if (!bl) {
                this.tasks.remove(i--);
                this.completed++;
            }

            try {
                Thread.sleep(this.waiting ? 0L : 10L);
            } catch (InterruptedException interruptedException) {
                interruptedException.printStackTrace();
            }
        }

        if (this.tasks.isEmpty()) {
            try {
                Thread.sleep(25L);
            } catch (InterruptedException interruptedException2) {
                interruptedException2.printStackTrace();
            }
        }
    }

    public void registerTask(ChunkIoTask chunkIoTask) {
        if (!this.tasks.contains(chunkIoTask)) {
            this.registered++;
            this.tasks.add(chunkIoTask);
        }
    }

    public void waitUntilFinished() throws InterruptedException {
        this.waiting = true;

        while (this.registered != this.completed) {
            Thread.sleep(10L);
        }

        this.waiting = false;
    }
}

