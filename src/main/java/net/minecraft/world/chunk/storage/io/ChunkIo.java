package net.minecraft.world.chunk.storage.io;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChunkIo implements Runnable {
    public static final ChunkIo INSTANCE = new ChunkIo();
    private List<ChunkIoTask> tasks = Collections.synchronizedList(new ArrayList<>());
    private volatile long registered = 0L;
    private volatile long completed = 0L;
    private volatile boolean waiting = false;

    private ChunkIo() {
        Thread var1 = new Thread(this, "File IO Thread");
        var1.setPriority(1);
        var1.start();
    }

    @Override
    public void run() {
        while (true) {
            this.runTasks();
        }
    }

    private void runTasks() {
        for (int var1 = 0; var1 < this.tasks.size(); var1++) {
            ChunkIoTask var2 = this.tasks.get(var1);
            boolean var3 = var2.run();
            if (!var3) {
                this.tasks.remove(var1--);
                this.completed++;
            }

            try {
                Thread.sleep(this.waiting ? 0L : 10L);
            } catch (InterruptedException var6) {
                var6.printStackTrace();
            }
        }

        if (this.tasks.isEmpty()) {
            try {
                Thread.sleep(25L);
            } catch (InterruptedException var5) {
                var5.printStackTrace();
            }
        }
    }

    public void registerTask(ChunkIoTask var1) {
        if (!this.tasks.contains(var1)) {
            this.registered++;
            this.tasks.add(var1);
        }
    }

    public void waitUntilFinished() {
        this.waiting = true;

        while (this.registered != this.completed) {
            Thread.sleep(10L);
        }

        this.waiting = false;
    }
}

