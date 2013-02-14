package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ViewMatcher {
    public abstract boolean isVisibleForView(Class<?> class_);

    public static ViewMatcher construct(Class<?>[] var0) {
        if (var0 == null) {
            return ViewMatcher$Empty.instance;
        }

        switch (var0.length) {
            case 0:
                return ViewMatcher$Empty.instance;
            case 1:
                return new ViewMatcher$Single(var0[0]);
            default:
                return new ViewMatcher$Multi(var0);
        }
    }
}

