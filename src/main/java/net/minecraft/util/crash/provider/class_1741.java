package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.world.World;

class class_1741 implements Callable {
    class_1741(World var1, int var2, int var3) {
        this.field_7176 = var1;
        this.field_7174 = var2;
        this.field_7175 = var3;
    }

    public String call() {
        return CrashReportSection.createPositionStringInt(this.field_7174, 0, this.field_7175);
    }
}

