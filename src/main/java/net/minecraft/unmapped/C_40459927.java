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

public class C_40459927 extends C_77204483 {
    private static final Logger f_30918458 = LogManager.getLogger();
    private final Stopwatch f_25019106 = Stopwatch.createUnstarted();
    private final Profiler[] f_36208792;
    private final C_63290426[] f_26483875;
    private final C_63290426[] f_92231570;

    public C_40459927(ResourceManager resourceManager, List<ResourceReloadListener<?>> list, @Nullable CompletableFuture<Void> completableFuture) {
        super(resourceManager, list, completableFuture);
        this.f_36208792 = new Profiler[list.size()];
        this.f_26483875 = new C_63290426[list.size()];
        this.f_92231570 = new C_63290426[list.size()];
    }

    @Override
    protected void m_26202771() {
        this.f_25019106.start();

        for (int i = 0; i < this.f_19845317.size(); i++) {
            this.f_36208792[i] = new Profiler(Utils.getTimeNanos(), () -> 0);
            this.f_54158673[i] = this.f_19845317.get(i).m_24588393(this.f_19112275, this.f_36208792[i]);
        }
    }

    @Override
    protected void m_05085979() {
        this.f_25019106.stop();
        int i = 0;
        f_30918458.info("Resource reload finished after " + this.f_25019106.elapsed(TimeUnit.MILLISECONDS) + " ms");

        for (int j = 0; j < this.f_19845317.size(); j++) {
            ResourceReloadListener<?> resourceReloadListener = this.f_19845317.get(j);
            C_63290426 c_63290426 = this.f_26483875[j];
            C_63290426 c_632904262 = this.f_92231570[j];
            int k = (int)((float)c_63290426.m_63357556() / 1000000.0F);
            int l = (int)((float)c_632904262.m_63357556() / 1000000.0F);
            int m = k + l;
            String string = resourceReloadListener.getClass().getSimpleName();
            f_30918458.info(string + " took approximately " + m + " ms (" + k + " ms preparing, " + l + " ms applying)");
            String string2 = c_63290426.m_74989049();
            if (string2.length() > 0) {
                f_30918458.debug(string + " preparations:\n" + string2);
            }

            String string3 = c_632904262.m_74989049();
            if (string3.length() > 0) {
                f_30918458.debug(string + " reload:\n" + string3);
            }

            f_30918458.info("----------");
            i += l;
        }

        f_30918458.info("Total blocking time: " + i + " ms");
    }

    @Override
    protected boolean m_36943135() {
        boolean bl = false;

        for (int i = 0; i < this.f_54158673.length; i++) {
            CompletableFuture<?> completableFuture = this.f_54158673[i];
            if (completableFuture.isDone()) {
                if (this.f_26483875[i] == null) {
                    this.f_26483875[i] = this.f_36208792[i].m_58755692();
                }
            } else {
                bl = true;
            }
        }

        if (bl) {
            this.f_54435642 = C_34489637.PREPARING;
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void m_90364949(ResourceReloadListener<?> resourceReloadListener, CompletableFuture<?> completableFuture, int i) {
        Profiler profiler = new Profiler(Utils.getTimeNanos(), () -> 0);
        ((ResourceReloadListener<Object>)resourceReloadListener).m_40864572(this.f_19112275, completableFuture.join(), profiler);
        this.f_92231570[i] = profiler.m_58755692();
    }
}

