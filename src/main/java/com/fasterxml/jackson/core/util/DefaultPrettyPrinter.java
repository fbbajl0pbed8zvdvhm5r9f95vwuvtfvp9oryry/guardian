package com.fasterxml.jackson.core.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.PrettyPrinter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DefaultPrettyPrinter implements PrettyPrinter {
    protected DefaultPrettyPrinter$Indenter _arrayIndenter = new DefaultPrettyPrinter$FixedSpaceIndenter();
    protected DefaultPrettyPrinter$Indenter _objectIndenter = new DefaultPrettyPrinter$Lf2SpacesIndenter();
    protected boolean _spacesInObjectEntries = true;
    protected int _nesting = 0;

    public void indentArraysWith(DefaultPrettyPrinter$Indenter var1) {
        this._arrayIndenter = var1 == null ? new DefaultPrettyPrinter$NopIndenter() : var1;
    }

    public void indentObjectsWith(DefaultPrettyPrinter$Indenter var1) {
        this._objectIndenter = var1 == null ? new DefaultPrettyPrinter$NopIndenter() : var1;
    }

    public void spacesInObjectEntries(boolean var1) {
        this._spacesInObjectEntries = var1;
    }

    @Override
    public void writeRootValueSeparator(JsonGenerator var1) {
        var1.writeRaw(' ');
    }

    @Override
    public void writeStartObject(JsonGenerator var1) {
        var1.writeRaw('{');
        if (!this._objectIndenter.isInline()) {
            this._nesting++;
        }
    }

    @Override
    public void beforeObjectEntries(JsonGenerator var1) {
        this._objectIndenter.writeIndentation(var1, this._nesting);
    }

    @Override
    public void writeObjectFieldValueSeparator(JsonGenerator var1) {
        if (this._spacesInObjectEntries) {
            var1.writeRaw(" : ");
        } else {
            var1.writeRaw(':');
        }
    }

    @Override
    public void writeObjectEntrySeparator(JsonGenerator var1) {
        var1.writeRaw(',');
        this._objectIndenter.writeIndentation(var1, this._nesting);
    }

    @Override
    public void writeEndObject(JsonGenerator var1, int var2) {
        if (!this._objectIndenter.isInline()) {
            this._nesting--;
        }

        if (var2 > 0) {
            this._objectIndenter.writeIndentation(var1, this._nesting);
        } else {
            var1.writeRaw(' ');
        }

        var1.writeRaw('}');
    }

    @Override
    public void writeStartArray(JsonGenerator var1) {
        if (!this._arrayIndenter.isInline()) {
            this._nesting++;
        }

        var1.writeRaw('[');
    }

    @Override
    public void beforeArrayValues(JsonGenerator var1) {
        this._arrayIndenter.writeIndentation(var1, this._nesting);
    }

    @Override
    public void writeArrayValueSeparator(JsonGenerator var1) {
        var1.writeRaw(',');
        this._arrayIndenter.writeIndentation(var1, this._nesting);
    }

    @Override
    public void writeEndArray(JsonGenerator var1, int var2) {
        if (!this._arrayIndenter.isInline()) {
            this._nesting--;
        }

        if (var2 > 0) {
            this._arrayIndenter.writeIndentation(var1, this._nesting);
        } else {
            var1.writeRaw(' ');
        }

        var1.writeRaw(']');
    }
}

