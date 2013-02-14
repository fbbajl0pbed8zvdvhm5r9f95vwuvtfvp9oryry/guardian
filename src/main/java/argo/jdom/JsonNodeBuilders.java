package argo.jdom;

import argo.jdom.JsonNodeBuilders$argo.jdom.JsonNodeBuilders__1;
import argo.jdom.JsonNodeBuilders$argo.jdom.JsonNodeBuilders__2;
import argo.jdom.JsonNodeBuilders$argo.jdom.JsonNodeBuilders__3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonNodeBuilders {
    public static JsonNodeBuilder<JsonNode> aNullBuilder() {
        return new JsonNodeBuilders__1();
    }

    public static JsonNodeBuilder<JsonNode> aTrueBuilder() {
        return new JsonNodeBuilders__2();
    }

    public static JsonNodeBuilder<JsonNode> aFalseBuilder() {
        return new JsonNodeBuilders__3();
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

