package com.fasterxml.jackson.jaxrs.json;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum Annotations {
    JACKSON,
    JAXB;
}

