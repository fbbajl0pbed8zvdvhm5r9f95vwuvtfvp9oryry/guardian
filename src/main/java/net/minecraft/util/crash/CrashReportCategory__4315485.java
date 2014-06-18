package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.block.state.BlockState;

final class CrashReportCategory__4315485 implements Callable {
    CrashReportCategory__4315485(BlockState var1) {
        this.f_2599436 = var1;
    }

    public String call() {
        return this.f_2599436.toString();
    }
}

