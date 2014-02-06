package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

@Environment(EnvType.CLIENT)
final class CrashReportCategory__88543491 implements Callable {
    CrashReportCategory__88543491(int var1, Block var2) {
        this.f_24752081 = var1;
        this.f_96036184 = var2;
    }

    public String call() {
        try {
            return String.format("ID #%d (%s // %s)", this.f_24752081, this.f_96036184.getTranslationKey(), this.f_96036184.getClass().getCanonicalName());
        } catch (Throwable var2) {
            return "ID #" + this.f_24752081;
        }
    }
}

