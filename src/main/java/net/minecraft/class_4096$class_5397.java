package net.minecraft;

import java.util.Random;

class class_4096$class_5397 {
    private final Random field_25600;
    private long field_25601;
    private long field_25602;
    private int field_25603;

    class_4096$class_5397(Random random, long l) {
        this.field_25600 = random;
        this.method_29926(l);
    }

    public void method_29926(long l) {
        this.field_25601 = l;
        int i = this.field_25603 + this.field_25600.nextInt(40) + 40;
        this.field_25603 = Math.min(i, 400);
        this.field_25602 = l + this.field_25603;
    }

    public boolean method_29927(long l) {
        return l - this.field_25601 < 400L;
    }

    public boolean method_29928(long l) {
        return l >= this.field_25602;
    }

    @Override
    public String toString() {
        return "RetryMarker{, previousAttemptAt="
            + this.field_25601
            + ", nextScheduledAttemptAt="
            + this.field_25602
            + ", currentDelay="
            + this.field_25603
            + '}';
    }
}

