package net.minecraft.unmapped;

import com.google.common.base.Stopwatch;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.util.Utils;
import net.minecraft.util.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_3176637 extends C_4064883 {
    private static final Logger f_8718468 = LogManager.getLogger();
    private final Stopwatch f_6873628 = Stopwatch.createUnstarted();
    private final Profiler[] f_6555980;
    private final C_8440064[] f_1011228;
    private final C_8440064[] f_3075168;

    public C_3176637(ResourceManager resourceManager, List<ResourceReloadListener<?>> list, @Nullable CompletableFuture<Void> completableFuture) {
        super(resourceManager, list, completableFuture);
        this.f_6555980 = new Profiler[list.size()];
        this.f_1011228 = new C_8440064[list.size()];
        this.f_3075168 = new C_8440064[list.size()];
    }

    @Override
    protected void m_5342211() {
        this.f_6873628.start();

        for (int i = 0; i < this.f_2918194.size(); i++) {
            this.f_6555980[i] = new Profiler(Utils.getTimeNanos(), () -> 0);
            this.f_2907334[i] = this.f_2918194.get(i).m_4229852(this.f_3440691, this.f_6555980[i]);
        }
    }

    @Override
    protected void m_2565107() {
        this.f_6873628.stop();
        int i = 0;
        f_8718468.info("Resource reload finished after " + this.f_6873628.elapsed(TimeUnit.MILLISECONDS) + " ms");

        for (int j = 0; j < this.f_2918194.size(); j++) {
            ResourceReloadListener<?> resourceReloadListener = this.f_2918194.get(j);
            C_8440064 c_8440064 = this.f_1011228[j];
            C_8440064 c_84400642 = this.f_3075168[j];
            int k = (int)((float)c_8440064.m_8573415() / 1000000.0F);
            int l = (int)((float)c_84400642.m_8573415() / 1000000.0F);
            int m = k + l;
            String string = resourceReloadListener.getClass().getSimpleName();
            f_8718468.info(string + " took approximately " + m + " ms (" + k + " ms preparing, " + l + " ms applying)");
            String string2 = c_8440064.m_0734266();
            if (string2.length() > 0) {
                f_8718468.debug(string + " preparations:\n" + string2);
            }

            String string3 = c_84400642.m_0734266();
            if (string3.length() > 0) {
                f_8718468.debug(string + " reload:\n" + string3);
            }

            f_8718468.info("----------");
            i += l;
        }

        f_8718468.info("Total blocking time: " + i + " ms");
    }

    @Override
    protected boolean m_4674965() {
        boolean bl = false;

        for (int i = 0; i < this.f_2907334.length; i++) {
            CompletableFuture<?> completableFuture = this.f_2907334[i];
            if (completableFuture.isDone()) {
                if (this.f_1011228[i] == null) {
                    this.f_1011228[i] = this.f_6555980[i].m_2227439();
                }
            } else {
                bl = true;
            }
        }

        if (bl) {
            this.f_1967329 = C_5231057.f_8010411;
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void m_8694097(ResourceReloadListener<?> resourceReloadListener, CompletableFuture<?> completableFuture, int i) {
        Profiler profiler = new Profiler(Utils.getTimeNanos(), () -> 0);
        ((ResourceReloadListener<Object>)resourceReloadListener).m_1532676(this.f_3440691, completableFuture.join(), profiler);
        this.f_3075168[i] = profiler.m_2227439();
    }
}

