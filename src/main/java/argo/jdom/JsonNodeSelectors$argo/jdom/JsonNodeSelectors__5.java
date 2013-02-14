package argo.jdom.JsonNodeSelectors$argo.jdom;

import argo.jdom.JsonNode;
import argo.jdom.JsonNodeType;
import argo.jdom.LeafFunctor;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__5 extends LeafFunctor<JsonNode, List<JsonNode>> {
    public boolean matchesNode(JsonNode var1) {
        return JsonNodeType.ARRAY == var1.getType();
    }

    @Override
    public String shortForm() {
        return "A short form array";
    }

    public List<JsonNode> typeSafeApplyTo(JsonNode var1) {
        return var1.getElements();
    }

    @Override
    public String toString() {
        return "an array";
    }
}

