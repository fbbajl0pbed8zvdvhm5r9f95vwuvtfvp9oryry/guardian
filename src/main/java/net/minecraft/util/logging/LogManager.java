package net.minecraft.util.logging;

import java.util.logging.Logger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface LogManager {
    @Environment(EnvType.SERVER)
    Logger getLogger();

    void warn(String text);

    void info(String text);

    void warn(String text, Throwable error);

    void warn(String text, Object... args);

    void severe(String text, Throwable error);

    void severe(String text);

    @Environment(EnvType.CLIENT)
    void fine(String text);
}

