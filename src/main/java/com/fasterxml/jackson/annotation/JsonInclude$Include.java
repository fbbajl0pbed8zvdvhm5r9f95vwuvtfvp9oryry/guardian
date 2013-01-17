package com.fasterxml.jackson.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum JsonInclude$Include {
    ALWAYS,
    NON_NULL,
    NON_DEFAULT,
    NON_EMPTY;
}

