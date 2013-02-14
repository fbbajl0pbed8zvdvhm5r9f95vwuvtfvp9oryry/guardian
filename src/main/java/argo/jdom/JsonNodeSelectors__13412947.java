package argo.jdom;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__13412947 extends LeafFunctor<JsonNode, Map<JsonStringNode, JsonNode>> {
    public boolean matchesNode(JsonNode var1) {
        return JsonNodeType.OBJECT == var1.getType();
    }

    @Override
    public String shortForm() {
        return "A short form object";
    }

    public Map<JsonStringNode, JsonNode> typeSafeApplyTo(JsonNode var1) {
        return var1.getFields();
    }

    @Override
    public String toString() {
        return "an object";
    }
}

