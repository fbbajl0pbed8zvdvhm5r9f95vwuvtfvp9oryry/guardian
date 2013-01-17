package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.SettableAnyProperty;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class PropertyValueBuffer {
    protected final JsonParser _parser;
    protected final DeserializationContext _context;
    protected final Object[] _creatorParameters;
    private int _paramsNeeded;
    private PropertyValue _buffered;

    public PropertyValueBuffer(JsonParser var1, DeserializationContext var2, int var3) {
        this._parser = var1;
        this._context = var2;
        this._paramsNeeded = var3;
        this._creatorParameters = new Object[var3];
    }

    public void inject(SettableBeanProperty[] var1) {
        int var2 = 0;

        for (int var3 = var1.length; var2 < var3; var2++) {
            SettableBeanProperty var4 = var1[var2];
            if (var4 != null) {
                this._creatorParameters[var2] = this._context.findInjectableValue(var4.getInjectableValueId(), var4, null);
            }
        }
    }

    protected final Object[] getParameters(Object[] var1) {
        if (var1 != null) {
            int var2 = 0;

            for (int var3 = this._creatorParameters.length; var2 < var3; var2++) {
                if (this._creatorParameters[var2] == null) {
                    Object var4 = var1[var2];
                    if (var4 != null) {
                        this._creatorParameters[var2] = var4;
                    }
                }
            }
        }

        return this._creatorParameters;
    }

    protected PropertyValue buffered() {
        return this._buffered;
    }

    public boolean isComplete() {
        return this._paramsNeeded <= 0;
    }

    public boolean assignParameter(int var1, Object var2) {
        this._creatorParameters[var1] = var2;
        return --this._paramsNeeded <= 0;
    }

    public void bufferProperty(SettableBeanProperty var1, Object var2) {
        this._buffered = new PropertyValue$Regular(this._buffered, var2, var1);
    }

    public void bufferAnyProperty(SettableAnyProperty var1, String var2, Object var3) {
        this._buffered = new PropertyValue$Any(this._buffered, var3, var1, var2);
    }

    public void bufferMapProperty(Object var1, Object var2) {
        this._buffered = new PropertyValue$Map(this._buffered, var2, var1);
    }
}

