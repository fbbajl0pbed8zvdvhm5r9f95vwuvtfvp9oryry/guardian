package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.crash.CrashReportSection;

@Environment(EnvType.CLIENT)
class class_4785 implements Callable {
    class_4785(WorldRenderer var1, double var2, double var4, double var6) {
        this.field_5182 = var1;
        this.field_5179 = var2;
        this.field_5180 = var4;
        this.field_5181 = var6;
    }

    public String call() {
        return CrashReportSection.createPositionString(this.field_5179, this.field_5180, this.field_5181);
    }
}

