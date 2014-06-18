package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.block.state.BlockState;

final class CrashReportCategory__56514075 implements Callable {
    CrashReportCategory__56514075(BlockState var1) {
        this.f_10640824 = var1;
    }

    public String call() {
        return this.f_10640824.toString();
    }
}

