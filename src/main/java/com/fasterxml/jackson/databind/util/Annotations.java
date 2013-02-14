package com.fasterxml.jackson.databind.util;

import java.lang.annotation.Annotation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Annotations {
    <A extends Annotation> A get(Class<A> class_);

    int size();
}

