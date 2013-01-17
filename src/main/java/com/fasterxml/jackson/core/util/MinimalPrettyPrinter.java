package com.fasterxml.jackson.core.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.PrettyPrinter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MinimalPrettyPrinter implements PrettyPrinter {
    public static final String DEFAULT_ROOT_VALUE_SEPARATOR = " ";
    protected String _rootValueSeparator = " ";

    public MinimalPrettyPrinter() {
        this(" ");
    }

    public MinimalPrettyPrinter(String var1) {
        this._rootValueSeparator = var1;
    }

    public void setRootValueSeparator(String var1) {
        this._rootValueSeparator = var1;
    }

    @Override
    public void writeRootValueSeparator(JsonGenerator var1) {
        if (this._rootValueSeparator != null) {
            var1.writeRaw(this._rootValueSeparator);
        }
    }

    @Override
    public void writeStartObject(JsonGenerator var1) {
        var1.writeRaw('{');
    }

    @Override
    public void beforeObjectEntries(JsonGenerator var1) {
    }

    @Override
    public void writeObjectFieldValueSeparator(JsonGenerator var1) {
        var1.writeRaw(':');
    }

    @Override
    public void writeObjectEntrySeparator(JsonGenerator var1) {
        var1.writeRaw(',');
    }

    @Override
    public void writeEndObject(JsonGenerator var1, int var2) {
        var1.writeRaw('}');
    }

    @Override
    public void writeStartArray(JsonGenerator var1) {
        var1.writeRaw('[');
    }

    @Override
    public void beforeArrayValues(JsonGenerator var1) {
    }

    @Override
    public void writeArrayValueSeparator(JsonGenerator var1) {
        var1.writeRaw(',');
    }

    @Override
    public void writeEndArray(JsonGenerator var1, int var2) {
        var1.writeRaw(']');
    }
}

