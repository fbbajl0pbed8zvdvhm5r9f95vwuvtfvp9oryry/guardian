package argo.jdom.JsonNodeSelectors$argo.jdom;

import argo.jdom.JsonNode;
import argo.jdom.JsonNodeType;
import argo.jdom.JsonStringNode;
import argo.jdom.LeafFunctor;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__2 extends LeafFunctor<JsonNode, Map<JsonStringNode, JsonNode>> {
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

