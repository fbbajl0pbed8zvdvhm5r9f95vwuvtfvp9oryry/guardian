package net.minecraft.snooper;

import net.minecraft.util.Logger;

public interface SnooperPopulator {
    void populateSnooper(Snooper snooper);

    void initSnooper(Snooper snooper);

    boolean isSnooperEnabled();

    Logger getLogger();
}

