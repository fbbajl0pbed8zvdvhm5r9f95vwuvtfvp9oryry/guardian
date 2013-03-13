package net.minecraft.util.snooper;

import net.minecraft.util.logging.LogManager;

public interface Snoopable {
    void addSnooperInfo(Snooper snooper);

    void addSnooper(Snooper snooper);

    boolean isSnooperEnabled();

    LogManager getLogManager();
}

