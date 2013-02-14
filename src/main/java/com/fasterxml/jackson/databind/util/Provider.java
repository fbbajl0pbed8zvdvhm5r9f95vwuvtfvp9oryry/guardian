package com.fasterxml.jackson.databind.util;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Provider<T> {
    Collection<T> provide();
}

