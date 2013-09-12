package net.minecraft.util;

import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class FileLogger implements Logger {
    private final java.util.logging.Logger logger;
    private final String name;
    private final String prefix;
    private final String logFilePath;

    public FileLogger(String var1, String var2, String var3) {
        this.logger = java.util.logging.Logger.getLogger(var1);
        this.prefix = var1;
        this.logFilePath = var2;
        this.name = var3;
        this.init();
    }

    private void init() {
        this.logger.setUseParentHandlers(false);

        for (Handler var4 : this.logger.getHandlers()) {
            this.logger.removeHandler(var4);
        }

        FileLogger__Formatter var6 = new FileLogger__Formatter(this, null);
        ConsoleHandler var7 = new ConsoleHandler();
        var7.setFormatter(var6);
        this.logger.addHandler(var7);

        try {
            FileHandler var8 = new FileHandler(this.name, true);
            var8.setFormatter(var6);
            this.logger.addHandler(var8);
        } catch (Exception var5) {
            this.logger.log(Level.WARNING, "Failed to log " + this.prefix + " to " + this.name, var5);
        }
    }

    @Environment(EnvType.SERVER)
    @Override
    public java.util.logging.Logger getLogger() {
        return this.logger;
    }

    @Override
    public void warning(String var1) {
        this.logger.log(Level.WARNING, var1);
    }

    @Override
    public void info(String var1) {
        this.logger.log(Level.INFO, var1);
    }

    @Override
    public void warning(String var1, Throwable var2) {
        this.logger.log(Level.WARNING, var1, var2);
    }

    @Override
    public void warning(String var1, Object... var2) {
        this.logger.log(Level.WARNING, var1, var2);
    }

    @Override
    public void severe(String var1, Throwable var2) {
        this.logger.log(Level.SEVERE, var1, var2);
    }

    @Override
    public void severe(String var1) {
        this.logger.log(Level.SEVERE, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void fine(String var1) {
        this.logger.log(Level.FINE, var1);
    }
}

