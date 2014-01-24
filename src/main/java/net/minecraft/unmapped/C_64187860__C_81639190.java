package net.minecraft.unmapped;

import java.util.concurrent.ThreadFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
class C_64187860__C_81639190 implements ThreadFactory {
    private static final Logger f_63088055 = LogManager.getLogger();
    private final ThreadGroup f_45320709;
    private final String f_28750111;

    private C_64187860__C_81639190(String var1) {
        this.f_28750111 = var1;
        this.f_45320709 = new C_64187860__C_81639190__56325229(this, var1 + "-threadgroup");
    }

    @Override
    public Thread newThread(Runnable var1) {
        return new Thread(this.f_45320709, var1, this.f_28750111);
    }
}

