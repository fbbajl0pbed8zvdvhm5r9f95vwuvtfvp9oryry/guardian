package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.ints.Int2BooleanFunction;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_38572019<T> implements C_70178026<T>, AutoCloseable, Runnable {
    private static final Logger f_33760448 = LogManager.getLogger();
    private final AtomicInteger f_45261583 = new AtomicInteger(0);
    public final C_24368129<? super T, ? extends Runnable> f_49242087;
    private final Executor f_65495349;
    private final String f_20532008;

    public static C_38572019<Runnable> m_29112897(Executor executor, String string) {
        return new C_38572019<>(new C_24368129.C_64022545<>(new ConcurrentLinkedQueue<>()), executor, string);
    }

    public C_38572019(C_24368129<? super T, ? extends Runnable> c_24368129, Executor executor, String string) {
        this.f_65495349 = executor;
        this.f_49242087 = c_24368129;
        this.f_20532008 = string;
    }

    private boolean m_06165774() {
        int i;
        do {
            i = this.f_45261583.get();
            if ((i & 3) != 0) {
                return false;
            }
        } while (!this.f_45261583.compareAndSet(i, i | 2));

        return true;
    }

    private void m_88944000() {
        int i;
        do {
            i = this.f_45261583.get();
        } while (!this.f_45261583.compareAndSet(i, i & -3));
    }

    private boolean m_17965434() {
        return (this.f_45261583.get() & 1) != 0 ? false : !this.f_49242087.m_32080558();
    }

    @Override
    public void close() {
        int i;
        do {
            i = this.f_45261583.get();
        } while (!this.f_45261583.compareAndSet(i, i | 1));
    }

    private boolean m_22013033() {
        return (this.f_45261583.get() & 2) != 0;
    }

    private boolean m_13549118() {
        if (!this.m_22013033()) {
            return false;
        }

        Runnable runnable = this.f_49242087.m_22700430();
        if (runnable == null) {
            return false;
        }

        runnable.run();
        return true;
    }

    @Override
    public void run() {
        try {
            this.m_79222695(i -> i == 0);
        } finally {
            this.m_88944000();
            this.m_26832241();
        }
    }

    @Override
    public void tell(T object) {
        this.f_49242087.m_38539340(object);
        this.m_26832241();
    }

    private void m_26832241() {
        if (this.m_17965434() && this.m_06165774()) {
            try {
                this.f_65495349.execute(this);
            } catch (RejectedExecutionException rejectedExecutionException) {
                try {
                    this.f_65495349.execute(this);
                } catch (RejectedExecutionException rejectedExecutionException2) {
                    f_33760448.error("Cound not schedule mailbox", rejectedExecutionException2);
                }
            }
        }
    }

    private int m_79222695(Int2BooleanFunction int2BooleanFunction) {
        int i = 0;

        while (int2BooleanFunction.get(i) && this.m_13549118()) {
            i++;
        }

        return i;
    }

    @Override
    public String toString() {
        return this.f_20532008 + " " + this.f_45261583.get() + " " + this.f_49242087.m_32080558();
    }

    @Override
    public String getName() {
        return this.f_20532008;
    }
}

