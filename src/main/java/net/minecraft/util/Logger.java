package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Logger {
    @Environment(EnvType.SERVER)
    java.util.logging.Logger getLogger();

    void warning(String string);

    void info(String string);

    void warning(String string, Throwable throwable);

    void warning(String string, Object... objects);

    void severe(String string, Throwable throwable);

    void severe(String string);

    @Environment(EnvType.CLIENT)
    void fine(String string);
}

