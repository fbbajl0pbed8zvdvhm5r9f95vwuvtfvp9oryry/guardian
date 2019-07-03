package net.minecraft.unmapped;

import java.util.concurrent.locks.LockSupport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.BlockableEventLoop;

@Environment(EnvType.CLIENT)
public class C_0273156 extends BlockableEventLoop<Runnable> {
    private Thread f_6878516 = this.m_5902314();
    private volatile boolean f_7237744;

    public C_0273156() {
        super("Sound executor");
    }

    private Thread m_5902314() {
        Thread thread = new Thread(this::m_2020753);
        thread.setDaemon(true);
        thread.setName("Sound engine");
        thread.start();
        return thread;
    }

    @Override
    protected Runnable wrapTask(Runnable runnable) {
        return runnable;
    }

    @Override
    protected boolean shouldRun(Runnable runnable) {
        return !this.f_7237744;
    }

    @Override
    protected Thread getThread() {
        return this.f_6878516;
    }

    private void m_2020753() {
        while (!this.f_7237744) {
            this.managedBlock(() -> this.f_7237744);
        }
    }

    @Override
    protected void waitForTasks() {
        LockSupport.park("waiting for tasks");
    }

    public void m_5640930() {
        this.f_7237744 = true;
        this.f_6878516.interrupt();

        try {
            this.f_6878516.join();
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }

        this.clearTasks();
        this.f_7237744 = false;
        this.f_6878516 = this.m_5902314();
    }
}

