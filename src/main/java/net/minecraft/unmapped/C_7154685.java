package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.ints.Int2BooleanFunction;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_7154685<T> implements C_6600273<T>, AutoCloseable, Runnable {
    private static final Logger f_4732992 = LogManager.getLogger();
    private final AtomicInteger f_6613663 = new AtomicInteger(0);
    public final C_3004225<? super T, ? extends Runnable> f_3270302;
    private final Executor f_5381953;
    private final String f_8781185;

    public static C_7154685<Runnable> m_6029101(Executor executor, String string) {
        return new C_7154685<>(new C_3004225.C_5362975<>(new ConcurrentLinkedQueue<>()), executor, string);
    }

    public C_7154685(C_3004225<? super T, ? extends Runnable> c_3004225, Executor executor, String string) {
        this.f_5381953 = executor;
        this.f_3270302 = c_3004225;
        this.f_8781185 = string;
    }

    private boolean m_6199897() {
        int i;
        do {
            i = this.f_6613663.get();
            if ((i & 3) != 0) {
                return false;
            }
        } while (!this.f_6613663.compareAndSet(i, i | 2));

        return true;
    }

    private void m_5268792() {
        int i;
        do {
            i = this.f_6613663.get();
        } while (!this.f_6613663.compareAndSet(i, i & -3));
    }

    private boolean m_6414151() {
        return (this.f_6613663.get() & 1) != 0 ? false : !this.f_3270302.m_1640009();
    }

    @Override
    public void close() {
        int i;
        do {
            i = this.f_6613663.get();
        } while (!this.f_6613663.compareAndSet(i, i | 1));
    }

    private boolean m_7662880() {
        return (this.f_6613663.get() & 2) != 0;
    }

    private boolean m_4442333() {
        if (!this.m_7662880()) {
            return false;
        }

        Runnable runnable = this.f_3270302.m_8647495();
        if (runnable == null) {
            return false;
        }

        runnable.run();
        return true;
    }

    @Override
    public void run() {
        try {
            this.m_1178957(i -> i == 0);
        } finally {
            this.m_5268792();
            this.m_7371150();
        }
    }

    @Override
    public void tell(T object) {
        this.f_3270302.m_0658499(object);
        this.m_7371150();
    }

    private void m_7371150() {
        if (this.m_6414151() && this.m_6199897()) {
            try {
                this.f_5381953.execute(this);
            } catch (RejectedExecutionException rejectedExecutionException) {
                try {
                    this.f_5381953.execute(this);
                } catch (RejectedExecutionException rejectedExecutionException2) {
                    f_4732992.error("Cound not schedule mailbox", rejectedExecutionException2);
                }
            }
        }
    }

    private int m_1178957(Int2BooleanFunction int2BooleanFunction) {
        int i = 0;

        while (int2BooleanFunction.get(i) && this.m_4442333()) {
            i++;
        }

        return i;
    }

    @Override
    public String toString() {
        return this.f_8781185 + " " + this.f_6613663.get() + " " + this.f_3270302.m_1640009();
    }

    @Override
    public String getName() {
        return this.f_8781185;
    }
}

