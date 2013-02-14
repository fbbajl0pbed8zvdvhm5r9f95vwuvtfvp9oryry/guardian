package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonNodeDeserializer extends BaseNodeDeserializer<JsonNode> {
    private static final JsonNodeDeserializer instance = new JsonNodeDeserializer();

    protected JsonNodeDeserializer() {
        super(JsonNode.class);
    }

    public static JsonDeserializer<? extends JsonNode> getDeserializer(Class<?> var0) {
        if (var0 == ObjectNode.class) {
            return JsonNodeDeserializer$ObjectDeserializer.getInstance();
        } else {
            return var0 == ArrayNode.class ? JsonNodeDeserializer$ArrayDeserializer.getInstance() : instance;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public JsonNode deserialize(JsonParser var1, DeserializationContext var2) {
        switch (var1.getCurrentToken()) {
            case START_OBJECT:
                return this.deserializeObject(var1, var2, var2.getNodeFactory());
            case START_ARRAY:
                return this.deserializeArray(var1, var2, var2.getNodeFactory());
            default:
                return this.deserializeAny(var1, var2, var2.getNodeFactory());
        }
    }
}

