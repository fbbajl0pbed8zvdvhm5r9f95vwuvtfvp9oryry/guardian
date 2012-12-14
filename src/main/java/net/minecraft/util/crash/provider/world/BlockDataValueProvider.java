package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;

final class BlockDataValueProvider implements Callable {
    BlockDataValueProvider(int var1) {
        this.dataValue = var1;
    }

    public String call() {
        if (this.dataValue < 0) {
            return "Unknown? (Got " + this.dataValue + ")";
        }

        String var1 = String.format("%4s", Integer.toBinaryString(this.dataValue)).replace(" ", "0");
        return String.format("%1$d / 0x%1$X / 0b%2$s", this.dataValue, var1);
    }
}

