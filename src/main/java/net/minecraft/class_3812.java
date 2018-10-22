package net.minecraft;

import java.util.Random;

public class class_3812 extends Random {
    private int field_19067;

    public class_3812() {
    }

    public class_3812(long l) {
        super(l);
    }

    public void method_17285(int i) {
        for (int j = 0; j < i; j++) {
            this.next(1);
        }
    }

    @Override
    protected int next(int i) {
        this.field_19067++;
        return super.next(i);
    }

    public long method_17286(int i, int j) {
        long l = i * 341873128712L + j * 132897987541L;
        this.setSeed(l);
        return l;
    }

    public long method_17288(long l, int i, int j) {
        this.setSeed(l);
        long m = this.nextLong() | 1L;
        long n = this.nextLong() | 1L;
        long o = i * m + j * n ^ l;
        this.setSeed(o);
        return o;
    }

    public long method_17290(long l, int i, int j) {
        long m = l + i + 10000 * j;
        this.setSeed(m);
        return m;
    }

    public long method_17291(long l, int i, int j) {
        this.setSeed(l);
        long m = this.nextLong();
        long n = this.nextLong();
        long o = i * m ^ j * n ^ l;
        this.setSeed(o);
        return o;
    }

    public long method_17289(long l, int i, int j, int k) {
        long m = i * 341873128712L + j * 132897987541L + l + k;
        this.setSeed(m);
        return m;
    }

    public static Random method_17287(int i, int j, long l, long m) {
        return new Random(l + i * i * 4987142 + i * 5947611 + j * j * 4392871L + j * 389711 ^ m);
    }
}

