package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeDeserializer$ObjectDeserializer extends BaseNodeDeserializer<ObjectNode> {
    protected static final JsonNodeDeserializer$ObjectDeserializer _instance = new JsonNodeDeserializer$ObjectDeserializer();

    protected JsonNodeDeserializer$ObjectDeserializer() {
        super(ObjectNode.class);
    }

    public static JsonNodeDeserializer$ObjectDeserializer getInstance() {
        return _instance;
    }

    public ObjectNode deserialize(JsonParser var1, DeserializationContext var2) {
        if (var1.getCurrentToken() == JsonToken.START_OBJECT) {
            var1.nextToken();
            return this.deserializeObject(var1, var2, var2.getNodeFactory());
        } else if (var1.getCurrentToken() == JsonToken.FIELD_NAME) {
            return this.deserializeObject(var1, var2, var2.getNodeFactory());
        } else {
            throw var2.mappingException(ObjectNode.class);
        }
    }
}

