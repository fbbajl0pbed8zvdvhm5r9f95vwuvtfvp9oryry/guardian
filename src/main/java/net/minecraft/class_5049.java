package net.minecraft;

import java.util.concurrent.ThreadFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
class class_5049 implements ThreadFactory {
    private static final Logger field_22792 = LogManager.getLogger();
    private final ThreadGroup field_22793;
    private final String field_22794;

    private class_5049(String var1) {
        this.field_22794 = var1;
        this.field_22793 = new class_5050(this, var1 + "-threadgroup");
    }

    @Override
    public Thread newThread(Runnable var1) {
        return new Thread(this.field_22793, var1, this.field_22794);
    }
}

