package net.minecraft.unmapped;

import java.time.Duration;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Utils;
import net.minecraft.util.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_8039257 implements C_5142493 {
    private static final Logger f_8998460 = LogManager.getLogger();
    private static final long f_9075759 = Duration.ofMillis(300L).toNanos();
    private final IntSupplier f_1730676;
    private final C_8039257.C_3377924 f_8418990 = new C_8039257.C_3377924();
    private final C_8039257.C_3377924 f_0457279 = new C_8039257.C_3377924();

    public C_8039257(IntSupplier intSupplier) {
        this.f_1730676 = intSupplier;
    }

    public C_8039257.C_0719492 m_0552333() {
        return this.f_8418990;
    }

    @Override
    public void start() {
        this.f_8418990.f_9500467.start();
        this.f_0457279.f_9500467.start();
    }

    @Override
    public void stop() {
        this.f_8418990.f_9500467.stop();
        this.f_0457279.f_9500467.stop();
    }

    @Override
    public void push(String string) {
        this.f_8418990.f_9500467.push(string);
        this.f_0457279.f_9500467.push(string);
    }

    @Override
    public void push(Supplier<String> supplier) {
        this.f_8418990.f_9500467.push(supplier);
        this.f_0457279.f_9500467.push(supplier);
    }

    @Override
    public void pop() {
        this.f_8418990.f_9500467.pop();
        this.f_0457279.f_9500467.pop();
    }

    @Override
    public void swap(String string) {
        this.f_8418990.f_9500467.swap(string);
        this.f_0457279.f_9500467.swap(string);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void swap(Supplier<String> supplier) {
        this.f_8418990.f_9500467.swap(supplier);
        this.f_0457279.f_9500467.swap(supplier);
    }

    public interface C_0719492 {
        boolean m_8879437();

        C_8440064 m_6977735();

        @Environment(EnvType.CLIENT)
        C_8440064 m_9075156();

        void m_4337041();
    }

    class C_3377924 implements C_8039257.C_0719492 {
        protected C_7843277 f_9500467 = C_0361706.f_8701212;

        private C_3377924() {
        }

        @Override
        public boolean m_8879437() {
            return this.f_9500467 != C_0361706.f_8701212;
        }

        @Override
        public C_8440064 m_6977735() {
            C_8440064 c_8440064 = this.f_9500467.m_2227439();
            this.f_9500467 = C_0361706.f_8701212;
            return c_8440064;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public C_8440064 m_9075156() {
            return this.f_9500467.m_2227439();
        }

        @Override
        public void m_4337041() {
            if (this.f_9500467 == C_0361706.f_8701212) {
                this.f_9500467 = new Profiler(Utils.getTimeNanos(), C_8039257.this.f_1730676);
            }
        }
    }
}

