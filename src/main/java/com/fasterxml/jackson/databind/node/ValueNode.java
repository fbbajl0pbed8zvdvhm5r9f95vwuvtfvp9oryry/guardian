package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ValueNode extends BaseJsonNode {
    protected ValueNode() {
    }

    @Override
    public <T extends JsonNode> T deepCopy() {
        return (T)this;
    }

    @Override
    public boolean isValueNode() {
        return true;
    }

    @Override
    public abstract JsonToken asToken();

    @Override
    public void serializeWithType(JsonGenerator var1, SerializerProvider var2, TypeSerializer var3) {
        var3.writeTypePrefixForScalar(this, var1);
        this.serialize(var1, var2);
        var3.writeTypeSuffixForScalar(this, var1);
    }

    @Override
    public JsonNode path(String var1) {
        return MissingNode.getInstance();
    }

    @Override
    public JsonNode path(int var1) {
        return MissingNode.getInstance();
    }

    @Override
    public String toString() {
        return this.asText();
    }
}

