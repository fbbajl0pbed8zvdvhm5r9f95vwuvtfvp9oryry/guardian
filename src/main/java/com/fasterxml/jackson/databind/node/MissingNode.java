package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MissingNode extends BaseJsonNode {
    private static final MissingNode instance = new MissingNode();

    private MissingNode() {
    }

    @Override
    public <T extends JsonNode> T deepCopy() {
        return (T)this;
    }

    public static MissingNode getInstance() {
        return instance;
    }

    @Override
    public JsonToken asToken() {
        return JsonToken.NOT_AVAILABLE;
    }

    @Override
    public boolean isMissingNode() {
        return true;
    }

    @Override
    public String asText() {
        return "";
    }

    @Override
    public JsonNode path(String var1) {
        return this;
    }

    @Override
    public JsonNode path(int var1) {
        return this;
    }

    @Override
    public final void serialize(JsonGenerator var1, SerializerProvider var2) {
        var1.writeNull();
    }

    @Override
    public void serializeWithType(JsonGenerator var1, SerializerProvider var2, TypeSerializer var3) {
        var1.writeNull();
    }

    @Override
    public boolean equals(Object var1) {
        return var1 == this;
    }

    @Override
    public String toString() {
        return "";
    }
}

