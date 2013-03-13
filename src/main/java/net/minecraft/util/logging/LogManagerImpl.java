package net.minecraft.util.logging;

import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class LogManagerImpl implements LogManager {
    private final Logger logger;
    private final String file;
    private final String name;
    private final String marker;

    public LogManagerImpl(String var1, String var2, String var3) {
        this.logger = Logger.getLogger(var1);
        this.name = var1;
        this.marker = var2;
        this.file = var3;
        this.initLogger();
    }

    private void initLogger() {
        this.logger.setUseParentHandlers(false);

        for (Handler var4 : this.logger.getHandlers()) {
            this.logger.removeHandler(var4);
        }

        LogFormatter var6 = new LogFormatter(this, null);
        ConsoleHandler var7 = new ConsoleHandler();
        var7.setFormatter(var6);
        this.logger.addHandler(var7);

        try {
            FileHandler var8 = new FileHandler(this.file, true);
            var8.setFormatter(var6);
            this.logger.addHandler(var8);
        } catch (Exception var5) {
            this.logger.log(Level.WARNING, "Failed to log " + this.name + " to " + this.file, var5);
        }
    }

    @Environment(EnvType.SERVER)
    @Override
    public Logger getLogger() {
        return this.logger;
    }

    @Override
    public void warn(String var1) {
        this.logger.log(Level.WARNING, var1);
    }

    @Override
    public void info(String var1) {
        this.logger.log(Level.INFO, var1);
    }

    @Override
    public void warn(String var1, Throwable var2) {
        this.logger.log(Level.WARNING, var1, var2);
    }

    @Override
    public void warn(String var1, Object... var2) {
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

