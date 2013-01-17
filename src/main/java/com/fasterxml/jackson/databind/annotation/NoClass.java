package com.fasterxml.jackson.databind.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NoClass {
    private NoClass() {
    }
}

