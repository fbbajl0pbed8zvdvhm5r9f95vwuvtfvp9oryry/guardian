package net.minecraft.unmapped;

import java.util.concurrent.ThreadFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
class C_8843576 implements ThreadFactory {
    private static final Logger f_8221475 = LogManager.getLogger();
    private final ThreadGroup f_7375028;
    private final String f_5341698;

    private C_8843576(String var1) {
        this.f_5341698 = var1;
        this.f_7375028 = new C_2955379(this, var1 + "-threadgroup");
    }

    @Override
    public Thread newThread(Runnable var1) {
        return new Thread(this.f_7375028, var1, this.f_5341698);
    }
}

