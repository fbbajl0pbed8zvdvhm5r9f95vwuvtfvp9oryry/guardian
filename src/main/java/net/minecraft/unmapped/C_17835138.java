package net.minecraft.unmapped;

import java.lang.Thread.UncaughtExceptionHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_17835138 implements UncaughtExceptionHandler {
    private final Logger f_09730354;

    public C_17835138(Logger logger) {
        this.f_09730354 = logger;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        this.f_09730354.error("Caught previously unhandled exception :");
        this.f_09730354.error(throwable);
    }
}

