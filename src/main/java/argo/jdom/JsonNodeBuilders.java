package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonNodeBuilders {
    public static JsonNodeBuilder<JsonNode> aNullBuilder() {
        return new JsonNodeBuilders__87562732();
    }

    public static JsonNodeBuilder<JsonNode> aTrueBuilder() {
        return new JsonNodeBuilders__70104989();
    }

    public static JsonNodeBuilder<JsonNode> aFalseBuilder() {
        return new JsonNodeBuilders__20232373();
    }

    public static JsonNodeBuilder<JsonNode> aNumberBuilder(String var0) {
        return new JsonNumberNodeBuilder(var0);
    }

    public static JsonStringNodeBuilder aStringBuilder(String var0) {
        return new JsonStringNodeBuilder(var0);
    }

    public static JsonObjectNodeBuilder anObjectBuilder() {
        return new JsonObjectNodeBuilder();
    }

    public static JsonArrayNodeBuilder anArrayBuilder() {
        return new JsonArrayNodeBuilder();
    }
}

