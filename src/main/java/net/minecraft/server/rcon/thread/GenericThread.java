package net.minecraft.server.rcon.thread;

import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class GenericThread implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final AtomicInteger UNIQUE_THREAD_ID = new AtomicInteger(0);
    private static final int MAX_STOP_WAIT = 5;
    protected volatile boolean running;
    protected final String name;
    @Nullable
    protected Thread thread;

    protected GenericThread(String string) {
        this.name = string;
    }

    public synchronized boolean start() {
        if (this.running) {
            return true;
        } else {
            this.running = true;
            String var10004 = this.name;
            this.thread = new Thread(this, var10004 + " #" + UNIQUE_THREAD_ID.incrementAndGet());
            this.thread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(LOGGER));
            this.thread.start();
            LOGGER.info((String)"Thread {} started", (Object)this.name);
            return true;
        }
    }

    public synchronized void stop() {
        this.running = false;
        if (null != this.thread) {
            int i = 0;

            while(this.thread.isAlive()) {
                try {
                    this.thread.join(1000L);
                    ++i;
                    if (i >= 5) {
                        LOGGER.warn((String)"Waited {} seconds attempting force stop!", (Object)i);
                    } else if (this.thread.isAlive()) {
                        LOGGER.warn((String)"Thread {} ({}) failed to exit after {} second(s)", (Object)this, this.thread.getState(), i, new Exception("Stack:"));
                        this.thread.interrupt();
                    }
                } catch (InterruptedException var3) {
                }
            }

            LOGGER.info((String)"Thread {} stopped", (Object)this.name);
            this.thread = null;
        }
    }

    public boolean isRunning() {
        return this.running;
    }
}

