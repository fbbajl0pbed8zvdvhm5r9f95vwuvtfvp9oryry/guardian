package net.minecraft;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_340$class_7412 {
    private static final int field_38986 = 500;
    private static final List<GarbageCollectorMXBean> field_38987 = ManagementFactory.getGarbageCollectorMXBeans();
    private long field_38988 = 0L;
    private long field_38989 = -1L;
    private long field_38990 = -1L;
    private long field_38991 = 0L;

    long method_43448(long l) {
        long m = System.currentTimeMillis();
        if (m - this.field_38988 < 500L) {
            return this.field_38991;
        }

        long n = method_43447();
        if (this.field_38988 != 0L && n == this.field_38990) {
            double d = (double)TimeUnit.SECONDS.toMillis(1L) / (m - this.field_38988);
            long o = l - this.field_38989;
            this.field_38991 = Math.round(o * d);
        }

        this.field_38988 = m;
        this.field_38989 = l;
        this.field_38990 = n;
        return this.field_38991;
    }

    private static long method_43447() {
        long l = 0L;

        for (GarbageCollectorMXBean garbageCollectorMXBean : field_38987) {
            l += garbageCollectorMXBean.getCollectionCount();
        }

        return l;
    }
}

