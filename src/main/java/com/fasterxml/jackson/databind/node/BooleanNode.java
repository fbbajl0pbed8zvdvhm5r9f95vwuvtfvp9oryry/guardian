package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.SerializerProvider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class BooleanNode extends ValueNode {
    public static final BooleanNode TRUE = new BooleanNode();
    public static final BooleanNode FALSE = new BooleanNode();

    private BooleanNode() {
    }

    public static BooleanNode getTrue() {
        return TRUE;
    }

    public static BooleanNode getFalse() {
        return FALSE;
    }

    public static BooleanNode valueOf(boolean var0) {
        return var0 ? TRUE : FALSE;
    }

    @Override
    public JsonToken asToken() {
        return this == TRUE ? JsonToken.VALUE_TRUE : JsonToken.VALUE_FALSE;
    }

    @Override
    public boolean isBoolean() {
        return true;
    }

    @Override
    public boolean booleanValue() {
        return this == TRUE;
    }

    @Override
    public String asText() {
        return this == TRUE ? "true" : "false";
    }

    @Override
    public boolean asBoolean() {
        return this == TRUE;
    }

    @Override
    public boolean asBoolean(boolean var1) {
        return this == TRUE;
    }

    @Override
    public int asInt(int var1) {
        return this == TRUE ? 1 : 0;
    }

    @Override
    public long asLong(long var1) {
        return this == TRUE ? 1L : 0L;
    }

    @Override
    public double asDouble(double var1) {
        return this == TRUE ? 1.0 : 0.0;
    }

    @Override
    public final void serialize(JsonGenerator var1, SerializerProvider var2) {
        var1.writeBoolean(this == TRUE);
    }

    @Override
    public boolean equals(Object var1) {
        return var1 == this;
    }
}

