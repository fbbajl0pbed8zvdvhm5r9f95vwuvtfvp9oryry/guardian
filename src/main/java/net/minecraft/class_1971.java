package net.minecraft;

import java.util.concurrent.atomic.AtomicReference;

class class_1971 {
    private AtomicReference[] field_8462 = new AtomicReference[100];

    public class_1971() {
        for (int var1 = 0; var1 < 100; var1++) {
            this.field_8462[var1] = new AtomicReference<>(new class_1972(0L, 0, 0.0, null));
        }
    }

    public void method_7444(int var1, long var2) {
        try {
            if (var1 < 0 || var1 >= 100) {
                return;
            }

            class_1972 var4;
            class_1972 var5;
            do {
                var4 = (class_1972)this.field_8462[var1].get();
                var5 = var4.method_7449(var2);
            } while (!this.field_8462[var1].compareAndSet(var4, var5));
        } catch (Exception var6) {
            if (class_1968.getLogger().isDebugEnabled()) {
                class_1968.getLogger().debug(class_1968.method_7441(), "NetStat failed with packetId: " + var1, var6);
            }
        }
    }

    public long method_7442() {
        long var1 = 0L;

        for (int var3 = 0; var3 < 100; var3++) {
            var1 += ((class_1972)this.field_8462[var3].get()).method_7448();
        }

        return var1;
    }

    public long method_7445() {
        long var1 = 0L;

        for (int var3 = 0; var3 < 100; var3++) {
            var1 += ((class_1972)this.field_8462[var3].get()).method_7451();
        }

        return var1;
    }

    public class_1970 method_7446() {
        int var1 = -1;
        class_1972 var2 = new class_1972(-1L, -1, 0.0, null);

        for (int var3 = 0; var3 < 100; var3++) {
            class_1972 var4 = (class_1972)this.field_8462[var3].get();
            if (class_1972.method_7450(var4) > class_1972.method_7450(var2)) {
                var1 = var3;
                var2 = var4;
            }
        }

        return new class_1970(var1, var2);
    }

    public class_1970 method_7447() {
        int var1 = -1;
        class_1972 var2 = new class_1972(-1L, -1, 0.0, null);

        for (int var3 = 0; var3 < 100; var3++) {
            class_1972 var4 = (class_1972)this.field_8462[var3].get();
            if (class_1972.method_7452(var4) > class_1972.method_7452(var2)) {
                var1 = var3;
                var2 = var4;
            }
        }

        return new class_1970(var1, var2);
    }

    public class_1970 method_7443(int var1) {
        return var1 >= 0 && var1 < 100 ? new class_1970(var1, (class_1972)this.field_8462[var1].get()) : null;
    }
}

