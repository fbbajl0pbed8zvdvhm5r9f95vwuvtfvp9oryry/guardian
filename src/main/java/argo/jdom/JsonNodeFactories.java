package argo.jdom;

import java.util.Arrays;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonNodeFactories {
    public static JsonNode nullNode() {
        return JsonConstants.NULL;
    }

    public static JsonNode trueNode() {
        return JsonConstants.TRUE;
    }

    public static JsonNode falseNode() {
        return JsonConstants.FALSE;
    }

    public static JsonStringNode string(String var0) {
        return new JsonStringNode(var0);
    }

    public static JsonNode number(String var0) {
        return new JsonNumberNode(var0);
    }

    public static JsonRootNode array(Iterable<JsonNode> var0) {
        return new JsonArray(var0);
    }

    public static JsonRootNode array(JsonNode... var0) {
        return array(Arrays.asList(var0));
    }

    public static JsonRootNode object(Map<JsonStringNode, JsonNode> var0) {
        return new JsonObject(var0);
    }
}

