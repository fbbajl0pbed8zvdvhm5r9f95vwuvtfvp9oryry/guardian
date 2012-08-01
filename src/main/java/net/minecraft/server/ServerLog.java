package net.minecraft.server;

import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServerLog {
    public static Logger LOGGER = Logger.getLogger("Minecraft");

    public static void init() {
        ServerLog__ConsoleFormatter var0 = new ServerLog__ConsoleFormatter();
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

