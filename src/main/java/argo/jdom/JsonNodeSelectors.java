package argo.jdom;

import argo.jdom.JsonNodeSelectors$argo.jdom.JsonNodeSelectors__1;
import argo.jdom.JsonNodeSelectors$argo.jdom.JsonNodeSelectors__2;
import argo.jdom.JsonNodeSelectors$argo.jdom.JsonNodeSelectors__3;
import argo.jdom.JsonNodeSelectors$argo.jdom.JsonNodeSelectors__4;
import argo.jdom.JsonNodeSelectors$argo.jdom.JsonNodeSelectors__5;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonNodeSelectors {
    public static JsonNodeSelector<JsonNode, String> aStringNode(Object... var0) {
        return chainOn(var0, new JsonNodeSelector<>(new JsonNodeSelectors__1()));
    }

    public static JsonNodeSelector<JsonNode, List<JsonNode>> anArrayNode(Object... var0) {
        return chainOn(var0, new JsonNodeSelector<>(new JsonNodeSelectors__5()));
    }

    public static JsonNodeSelector<JsonNode, Map<JsonStringNode, JsonNode>> anObjectNode(Object... var0) {
        return chainOn(var0, new JsonNodeSelector<>(new JsonNodeSelectors__2()));
    }

    public static JsonNodeSelector<Map<JsonStringNode, JsonNode>, JsonNode> aField(String var0) {
        return aField(JsonNodeFactories.string(var0));
    }

    public static JsonNodeSelector<Map<JsonStringNode, JsonNode>, JsonNode> aField(JsonStringNode var0) {
        return new JsonNodeSelector<>(new JsonNodeSelectors__3(var0));
    }

    public static JsonNodeSelector<JsonNode, JsonNode> anObjectNodeWithField(String var0) {
        return anObjectNode().with(aField(var0));
    }

    public static JsonNodeSelector<List<JsonNode>, JsonNode> anElement(int var0) {
        return new JsonNodeSelector<>(new JsonNodeSelectors__4(var0));
    }

    public static JsonNodeSelector<JsonNode, JsonNode> anArrayNodeWithElement(int var0) {
        return anArrayNode().with(anElement(var0));
    }

    private static <T> JsonNodeSelector<JsonNode, T> chainOn(Object[] var0, JsonNodeSelector<JsonNode, T> var1) {
        JsonNodeSelector var2 = var1;

        for (int var3 = var0.length - 1; var3 >= 0; var3--) {
            if (var0[var3] instanceof Integer) {
                var2 = chainedJsonNodeSelector(anArrayNodeWithElement((Integer)var0[var3]), var2);
            } else {
                if (!(var0[var3] instanceof String)) {
                    throw new IllegalArgumentException(
                        "Element ["
                            + var0[var3]
                            + "] of path elements"
                            + " ["
                            + Arrays.toString(var0)
                            + "] was of illegal type ["
                            + var0[var3].getClass().getCanonicalName()
                            + "]; only Integer and String are valid."
                    );
                }

                var2 = chainedJsonNodeSelector(anObjectNodeWithField((String)var0[var3]), var2);
            }
        }

        return var2;
    }

    private static <T, U, V> JsonNodeSelector<T, V> chainedJsonNodeSelector(JsonNodeSelector<T, U> var0, JsonNodeSelector<U, V> var1) {
        return new JsonNodeSelector<>(new ChainedFunctor<>(var0, var1));
    }
}

