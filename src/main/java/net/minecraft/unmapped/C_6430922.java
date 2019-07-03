package net.minecraft.unmapped;

import java.lang.Thread.UncaughtExceptionHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_6430922 implements UncaughtExceptionHandler {
    private final Logger f_5678800;

    public C_6430922(Logger logger) {
        this.f_5678800 = logger;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        this.f_5678800.error("Caught previously unhandled exception :");
        this.f_5678800.error(throwable);
    }
}

