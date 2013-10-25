package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.world.chunk.Chunk;

class class_1768 implements Callable {
    class_1768(Chunk var1, int var2, int var3, int var4) {
        this.field_7508 = var1;
        this.field_7505 = var2;
        this.field_7506 = var3;
        this.field_7507 = var4;
    }

    public String call() {
        return CrashReportSection.createPositionStringInt(this.field_7505, this.field_7506, this.field_7507);
    }
}

