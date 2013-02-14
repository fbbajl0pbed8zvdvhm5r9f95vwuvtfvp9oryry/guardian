package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class ViewMatcher$Empty extends ViewMatcher {
    static final ViewMatcher$Empty instance = new ViewMatcher$Empty();

    private ViewMatcher$Empty() {
    }

    @Override
    public boolean isVisibleForView(Class<?> var1) {
        return false;
    }
}

