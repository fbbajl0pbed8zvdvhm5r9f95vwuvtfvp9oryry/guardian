package net.minecraft.client.sounds;

import java.util.concurrent.locks.LockSupport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.util.thread.BlockableEventLoop;

/**
 * The SoundEngineExecutor class is responsible for executing sound-related tasks in a separate thread.
 * <p>
 * It extends the BlockableEventLoop class, providing an event loop for managing and executing tasks.
 */
@Environment(EnvType.CLIENT)
public class SoundEngineExecutor extends BlockableEventLoop<Runnable> {
    private Thread thread = this.createThread();
    private volatile boolean shutdown;

    public SoundEngineExecutor() {
        super("Sound executor");
    }

    /**
     * Creates and starts a new thread for executing sound-related tasks.
     * <p>
     * @return The created thread
     */
    private Thread createThread() {
        Thread thread = new Thread(this::run);
        thread.setDaemon(true);
        thread.setName("Sound engine");
        thread.setUncaughtExceptionHandler(
            (threadx, throwable) -> Minecraft.getInstance()
                .delayCrash(CrashReport.forThrowable(throwable, "Uncaught exception on thread: " + threadx.getName()))
        );
        thread.start();
        return thread;
    }

    /**
     * Wraps the given runnable task. In this case, the original runnable is returned as-is.
     * <p>
     * @return The wrapped runnable task
     * 
     * @param runnable The original runnable task
     */
    @Override
    public Runnable wrapRunnable(Runnable runnable) {
        return runnable;
    }

    @Override
    public void schedule(Runnable task) {
        if (!this.shutdown) {
            super.schedule(task);
        }
    }

    /**
     * Determines whether the given runnable task should be run or not.
     * It depends on the shutdown state of the SoundEngineExecutor.
     * <p>
     * @return true if the task should run, false otherwise
     * 
     * @param runnable The runnable task
     */
    @Override
    protected boolean shouldRun(Runnable runnable) {
        return !this.shutdown;
    }

    /**
     * {@return The currently running thread}
     */
    @Override
    protected Thread getRunningThread() {
        return this.thread;
    }

    /**
     * The main run loop of the SoundEngineExecutor.
     * It continuously blocks until the shutdown state is true.
     */
    private void run() {
        while (!this.shutdown) {
            this.managedBlock(() -> this.shutdown);
        }
    }

    /**
     * Waits for all tasks to complete.
     * This method uses LockSupport.park() to wait indefinitely.
     */
    @Override
    protected void waitForTasks() {
        LockSupport.park("waiting for tasks");
    }

    public void shutDown() {
        this.shutdown = true;
        this.dropAllTasks();
        this.thread.interrupt();

        try {
            this.thread.join();
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    public void startUp() {
        this.shutdown = false;
        this.thread = this.createThread();
    }
}

