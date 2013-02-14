package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.node.ArrayNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeDeserializer$ArrayDeserializer extends BaseNodeDeserializer<ArrayNode> {
    protected static final JsonNodeDeserializer$ArrayDeserializer _instance = new JsonNodeDeserializer$ArrayDeserializer();

    protected JsonNodeDeserializer$ArrayDeserializer() {
        super(ArrayNode.class);
    }

    public static JsonNodeDeserializer$ArrayDeserializer getInstance() {
        return _instance;
    }

    public ArrayNode deserialize(JsonParser var1, DeserializationContext var2) {
        if (var1.isExpectedStartArrayToken()) {
            return this.deserializeArray(var1, var2, var2.getNodeFactory());
        } else {
            throw var2.mappingException(ArrayNode.class);
        }
    }
}

