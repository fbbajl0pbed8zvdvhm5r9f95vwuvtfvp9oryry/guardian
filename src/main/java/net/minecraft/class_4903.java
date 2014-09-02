package net.minecraft;

import java.util.concurrent.Callable;

final class class_4903 implements Callable {
    class_4903(int var1) {
        this.field_5355 = var1;
    }

    public String call() {
        if (this.field_5355 < 0) {
            return "Unknown? (Got " + this.field_5355 + ")";
        }

        String var1 = String.format("%4s", Integer.toBinaryString(this.field_5355)).replace(" ", "0");
        return String.format("%1$d / 0x%1$X / 0b%2$s", this.field_5355, var1);
    }
}

