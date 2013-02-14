package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class ViewMatcher$Single extends ViewMatcher {
    private final Class<?> _view;

    public ViewMatcher$Single(Class<?> var1) {
        this._view = var1;
    }

    @Override
    public boolean isVisibleForView(Class<?> var1) {
        return var1 == this._view || this._view.isAssignableFrom(var1);
    }
}

