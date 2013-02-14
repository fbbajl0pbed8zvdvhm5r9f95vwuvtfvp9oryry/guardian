package com.fasterxml.jackson.databind.introspect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface WithMember<T> {
    T withMember(AnnotatedMember annotatedMember);
}

