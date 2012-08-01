package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonNodeBuilders {
    public static JsonNodeBuilder aNullBuilder() {
        return new JsonNodeBuilders__0564609();
    }

    public static JsonNodeBuilder aTrueBuilder() {
        return new JsonNodeBuilders__8269353();
    }

    public static JsonNodeBuilder aFalseBuilder() {
        return new JsonNodeBuilders__6065941();
    }

    public static JsonNodeBuilder aNumberBuilder(String var0) {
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

