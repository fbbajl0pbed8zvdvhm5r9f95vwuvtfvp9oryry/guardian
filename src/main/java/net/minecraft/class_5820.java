package net.minecraft;

import java.util.concurrent.atomic.AtomicLong;

public class class_5820 implements class_5819 {
    private final AtomicLong field_28766 = new AtomicLong();
    private boolean field_28767 = false;

    public class_5820(long l) {
        this.setSeed(l);
    }

    public void setSeed(long l) {
        if (!this.field_28766.compareAndSet(this.field_28766.get(), (l ^ 25214903917L) & 281474976710655L)) {
            throw class_5798.method_33564("SimpleRandomSource");
        }
    }

    private int method_33651(int i) {
        long l = this.field_28766.get();
        long m = l * 25214903917L + 11L & 281474976710655L;
        if (!this.field_28766.compareAndSet(l, m)) {
            throw class_5798.method_33564("SimpleRandomSource");
        } else {
            return (int)(m >> 48 - i);
        }
    }

    @Override
    public int nextInt() {
        return this.method_33651(32);
    }

    @Override
    public int nextInt(int i) {
        if (i <= 0) {
            throw new IllegalArgumentException("Bound must be positive");
        }

        if ((i & i - 1) == 0) {
            return (int)((long)i * this.method_33651(31) >> 31);
        }

        int j;
        int k;
        do {
            j = this.method_33651(31);
            k = j % i;
        } while (j - k + (i - 1) < 0);

        return k;
    }

    @Override
    public double nextDouble() {
        return (((long)this.method_33651(26) << 27) + this.method_33651(27)) * 1.110223E-16F;
    }
}

