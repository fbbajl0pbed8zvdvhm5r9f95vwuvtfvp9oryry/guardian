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

public class C_78821150 implements C_74621486 {
    private static final Logger f_38155581 = LogManager.getLogger();
    private static final long f_58210580 = Duration.ofMillis(300L).toNanos();
    private final IntSupplier f_95458839;
    private final C_78821150.C_17670213 f_55363684 = new C_78821150.C_17670213();
    private final C_78821150.C_17670213 f_74639937 = new C_78821150.C_17670213();

    public C_78821150(IntSupplier intSupplier) {
        this.f_95458839 = intSupplier;
    }

    public C_78821150.C_33660798 m_84934006() {
        return this.f_55363684;
    }

    @Override
    public void start() {
        this.f_55363684.f_29487724.start();
        this.f_74639937.f_29487724.start();
    }

    @Override
    public void stop() {
        this.f_55363684.f_29487724.stop();
        this.f_74639937.f_29487724.stop();
    }

    @Override
    public void push(String string) {
        this.f_55363684.f_29487724.push(string);
        this.f_74639937.f_29487724.push(string);
    }

    @Override
    public void push(Supplier<String> supplier) {
        this.f_55363684.f_29487724.push(supplier);
        this.f_74639937.f_29487724.push(supplier);
    }

    @Override
    public void pop() {
        this.f_55363684.f_29487724.pop();
        this.f_74639937.f_29487724.pop();
    }

    @Override
    public void swap(String string) {
        this.f_55363684.f_29487724.swap(string);
        this.f_74639937.f_29487724.swap(string);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void swap(Supplier<String> supplier) {
        this.f_55363684.f_29487724.swap(supplier);
        this.f_74639937.f_29487724.swap(supplier);
    }

    class C_17670213 implements C_78821150.C_33660798 {
        protected C_91661102 f_29487724 = C_45729948.f_29046737;

        private C_17670213() {
        }

        @Override
        public boolean m_65203176() {
            return this.f_29487724 != C_45729948.f_29046737;
        }

        @Override
        public C_63290426 m_56379009() {
            C_63290426 c_63290426 = this.f_29487724.m_58755692();
            this.f_29487724 = C_45729948.f_29046737;
            return c_63290426;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public C_63290426 m_31863081() {
            return this.f_29487724.m_58755692();
        }

        @Override
        public void m_46542442() {
            if (this.f_29487724 == C_45729948.f_29046737) {
                this.f_29487724 = new Profiler(Utils.getTimeNanos(), C_78821150.this.f_95458839);
            }
        }
    }

    public interface C_33660798 {
        boolean m_65203176();

        C_63290426 m_56379009();

        @Environment(EnvType.CLIENT)
        C_63290426 m_31863081();

        void m_46542442();
    }
}

