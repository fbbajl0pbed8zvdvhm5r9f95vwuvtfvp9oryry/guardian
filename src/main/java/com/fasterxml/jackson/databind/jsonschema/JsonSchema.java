package com.fasterxml.jackson.databind.jsonschema;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonSchema {
    private final ObjectNode schema;

    @JsonCreator
    public JsonSchema(ObjectNode var1) {
        this.schema = var1;
    }

    @JsonValue
    public ObjectNode getSchemaNode() {
        return this.schema;
    }

    @Override
    public String toString() {
        return this.schema.toString();
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        }

        if (var1 == null) {
            return false;
        }

        if (!(var1 instanceof JsonSchema)) {
            return false;
        }

        JsonSchema var2 = (JsonSchema)var1;
        return this.schema == null ? var2.schema == null : this.schema.equals(var2.schema);
    }

    public static JsonNode getDefaultSchemaNode() {
        ObjectNode var0 = JsonNodeFactory.instance.objectNode();
        var0.put("type", "any");
        return var0;
    }
}

