package net.minecraft.unmapped;

import java.util.concurrent.locks.LockSupport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.BlockableEventLoop;

@Environment(EnvType.CLIENT)
public class C_08606877 extends BlockableEventLoop<Runnable> {
    private Thread f_71669900 = this.m_62103946();
    private volatile boolean f_88661861;

    public C_08606877() {
        super("Sound executor");
    }

    private Thread m_62103946() {
        Thread thread = new Thread(this::m_08224520);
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
        return !this.f_88661861;
    }

    @Override
    protected Thread getThread() {
        return this.f_71669900;
    }

    private void m_08224520() {
        while (!this.f_88661861) {
            this.managedBlock(() -> this.f_88661861);
        }
    }

    @Override
    protected void waitForTasks() {
        LockSupport.park("waiting for tasks");
    }

    public void m_00631699() {
        this.f_88661861 = true;
        this.f_71669900.interrupt();

        try {
            this.f_71669900.join();
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }

        this.clearTasks();
        this.f_88661861 = false;
        this.f_71669900 = this.m_62103946();
    }
}

