package net.minecraft.util;

import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LogFileWriter {
    public static Logger LOGGER = Logger.getLogger("Minecraft");

    public static void method_1974() {
        LogFormatter var0 = new LogFormatter();
        LOGGER.setUseParentHandlers(false);
        ConsoleHandler var1 = new ConsoleHandler();
        var1.setFormatter(var0);
        LOGGER.addHandler(var1);

        try {
            FileHandler var2 = new FileHandler("server.log", true);
            var2.setFormatter(var0);
            LOGGER.addHandler(var2);
        } catch (Exception var3) {
            LOGGER.log(Level.WARNING, "Failed to log to server.log", var3);
        }
    }
}

