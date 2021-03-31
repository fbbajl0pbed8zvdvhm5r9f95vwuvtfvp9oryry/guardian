package net.minecraft;

import net.minecraft.test.GameTestException;
import net.minecraft.test.TimedTaskRunner;

public class class_4693$class_6304 {
    private static final long field_33154 = -1L;
    private long field_33155;

    public class_4693$class_6304(TimedTaskRunner timedTaskRunner) {
        this.field_33153 = timedTaskRunner;
        this.field_33155 = -1L;
    }

    void method_36093(long l) {
        if (this.field_33155 != -1L) {
            throw new IllegalStateException("Condition already triggered at " + this.field_33155);
        }

        this.field_33155 = l;
    }

    public void method_36092() {
        long l = TimedTaskRunner.method_36082(this.field_33153).getTick();
        if (this.field_33155 != l) {
            if (this.field_33155 == -1L) {
                throw new GameTestException("Condition not triggered (t=" + l + ")");
            } else {
                throw new GameTestException("Condition triggered at " + this.field_33155 + ", (t=" + l + ")");
            }
        }
    }
}

