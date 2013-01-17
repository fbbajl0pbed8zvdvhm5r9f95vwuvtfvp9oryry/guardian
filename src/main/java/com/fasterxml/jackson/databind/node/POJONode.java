package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.SerializerProvider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class POJONode extends ValueNode {
    protected final Object _value;

    public POJONode(Object var1) {
        this._value = var1;
    }

    @Override
    public JsonToken asToken() {
        return JsonToken.VALUE_EMBEDDED_OBJECT;
    }

    @Override
    public boolean isPojo() {
        return true;
    }

    @Override
    public byte[] binaryValue() {
        return this._value instanceof byte[] ? (byte[])this._value : super.binaryValue();
    }

    @Override
    public String asText() {
        return this._value == null ? "null" : this._value.toString();
    }

    @Override
    public boolean asBoolean(boolean var1) {
        return this._value != null && this._value instanceof Boolean ? (Boolean)this._value : var1;
    }

    @Override
    public int asInt(int var1) {
        return this._value instanceof Number ? ((Number)this._value).intValue() : var1;
    }

    @Override
    public long asLong(long var1) {
        return this._value instanceof Number ? ((Number)this._value).longValue() : var1;
    }

    @Override
    public double asDouble(double var1) {
        return this._value instanceof Number ? ((Number)this._value).doubleValue() : var1;
    }

    @Override
    public final void serialize(JsonGenerator var1, SerializerProvider var2) {
        if (this._value == null) {
            var1.writeNull();
        } else {
            var1.writeObject(this._value);
        }
    }

    public Object getPojo() {
        return this._value;
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        }

        if (var1 == null) {
            return false;
        }

        if (var1.getClass() != this.getClass()) {
            return false;
        }

        POJONode var2 = (POJONode)var1;
        return this._value == null ? var2._value == null : this._value.equals(var2._value);
    }

    @Override
    public int hashCode() {
        return this._value.hashCode();
    }

    @Override
    public String toString() {
        return String.valueOf(this._value);
    }
}

