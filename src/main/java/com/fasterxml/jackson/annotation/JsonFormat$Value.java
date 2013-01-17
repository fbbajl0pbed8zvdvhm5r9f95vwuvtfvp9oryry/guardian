package com.fasterxml.jackson.annotation;

import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonFormat$Value {
    private final String pattern;
    private final JsonFormat$Shape shape;
    private final Locale locale;
    private final TimeZone timezone;

    public JsonFormat$Value(JsonFormat var1) {
        this(var1.pattern(), var1.shape(), var1.locale(), var1.timezone());
    }

    public JsonFormat$Value(String var1, JsonFormat$Shape var2, String var3, String var4) {
        this.pattern = var1;
        this.shape = var2;
        if (var3 != null && var3.length() != 0 && !"##default".equals(var3)) {
            this.locale = new Locale(var3);
        } else {
            this.locale = null;
        }

        if (var4 != null && var4.length() != 0 && !"##default".equals(var4)) {
            this.timezone = TimeZone.getTimeZone(var4);
        } else {
            this.timezone = null;
        }
    }

    public String getPattern() {
        return this.pattern;
    }

    public JsonFormat$Shape getShape() {
        return this.shape;
    }

    public Locale getLocale() {
        return this.locale;
    }

    public TimeZone getTimeZone() {
        return this.timezone;
    }
}

