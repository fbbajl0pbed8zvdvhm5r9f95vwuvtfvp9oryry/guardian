package com.fasterxml.jackson.jaxrs.json.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JSONP$Def {
    public final String method;
    public final String prefix;
    public final String suffix;

    public JSONP$Def(String var1) {
        this.method = var1;
        this.prefix = null;
        this.suffix = null;
    }

    public JSONP$Def(JSONP var1) {
        this.method = emptyAsNull(var1.value());
        this.prefix = emptyAsNull(var1.prefix());
        this.suffix = emptyAsNull(var1.suffix());
    }

    private static final String emptyAsNull(String var0) {
        return var0 != null && var0.length() != 0 ? var0 : null;
    }
}

