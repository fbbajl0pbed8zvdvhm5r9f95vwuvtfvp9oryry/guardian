package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class ViewMatcher$Multi extends ViewMatcher {
    private final Class<?>[] _views;

    public ViewMatcher$Multi(Class<?>[] var1) {
        this._views = var1;
    }

    @Override
    public boolean isVisibleForView(Class<?> var1) {
        int var2 = 0;

        for (int var3 = this._views.length; var2 < var3; var2++) {
            Class var4 = this._views[var2];
            if (var1 == var4 || var4.isAssignableFrom(var1)) {
                return true;
            }
        }

        return false;
    }
}

