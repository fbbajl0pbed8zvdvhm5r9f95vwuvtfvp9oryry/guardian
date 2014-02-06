package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

@Environment(EnvType.CLIENT)
final class CrashReportCategory__1454975 implements Callable {
    CrashReportCategory__1454975(int var1, Block var2) {
        this.f_9396985 = var1;
        this.f_8497992 = var2;
    }

    public String call() {
        try {
            return String.format("ID #%d (%s // %s)", this.f_9396985, this.f_8497992.getTranslationKey(), this.f_8497992.getClass().getCanonicalName());
        } catch (Throwable var2) {
            return "ID #" + this.f_9396985;
        }
    }
}

