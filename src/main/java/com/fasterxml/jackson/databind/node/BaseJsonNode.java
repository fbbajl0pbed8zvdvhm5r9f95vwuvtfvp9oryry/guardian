package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializable;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class BaseJsonNode extends JsonNode implements JsonSerializable {
    protected BaseJsonNode() {
    }

    @Override
    public JsonNode findValue(String var1) {
        return null;
    }

    @Override
    public final JsonNode findPath(String var1) {
        JsonNode var2 = this.findValue(var1);
        return var2 == null ? MissingNode.getInstance() : var2;
    }

    public ObjectNode findParent(String var1) {
        return null;
    }

    @Override
    public List<JsonNode> findValues(String var1, List<JsonNode> var2) {
        return var2;
    }

    @Override
    public List<String> findValuesAsText(String var1, List<String> var2) {
        return var2;
    }

    @Override
    public List<JsonNode> findParents(String var1, List<JsonNode> var2) {
        return var2;
    }

    @Override
    public JsonParser traverse() {
        return new TreeTraversingParser(this);
    }

    @Override
    public abstract JsonToken asToken();

    @Override
    public JsonParser$NumberType numberType() {
        return null;
    }

    @Override
    public abstract void serialize(JsonGenerator jsonGenerator, SerializerProvider serializerProvider);

    @Override
    public abstract void serializeWithType(JsonGenerator jsonGenerator, SerializerProvider serializerProvider, TypeSerializer typeSerializer);
}

