package argo.jdom;

import argo.jdom.JsonArray$argo.jdom.JsonArray__1;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonArray extends JsonRootNode {
    private final List<JsonNode> elements;

    JsonArray(Iterable<JsonNode> var1) {
        this.elements = asList(var1);
    }

    @Override
    public JsonNodeType getType() {
        return JsonNodeType.ARRAY;
    }

    @Override
    public List<JsonNode> getElements() {
        return new ArrayList<>(this.elements);
    }

    @Override
    public String getText() {
        throw new IllegalStateException("Attempt to get text on a JsonNode without text.");
    }

    @Override
    public Map<JsonStringNode, JsonNode> getFields() {
        throw new IllegalStateException("Attempt to get fields on a JsonNode without fields.");
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 != null && this.getClass() == var1.getClass()) {
            JsonArray var2 = (JsonArray)var1;
            return this.elements.equals(var2.elements);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.elements.hashCode();
    }

    @Override
    public String toString() {
        return "JsonArray elements:[" + this.elements + "]";
    }

    private static List<JsonNode> asList(Iterable<JsonNode> var0) {
        return new JsonArray__1(var0);
    }
}

