package com.fasterxml.jackson.databind.cfg;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ConfigFeature {
    boolean enabledByDefault();

    int getMask();
}

