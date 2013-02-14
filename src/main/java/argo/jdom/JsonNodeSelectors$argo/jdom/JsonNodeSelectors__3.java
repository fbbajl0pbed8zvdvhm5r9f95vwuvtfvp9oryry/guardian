package argo.jdom.JsonNodeSelectors$argo.jdom;

import argo.jdom.JsonNode;
import argo.jdom.JsonStringNode;
import argo.jdom.LeafFunctor;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__3 extends LeafFunctor<Map<JsonStringNode, JsonNode>, JsonNode> {
    JsonNodeSelectors__3(JsonStringNode var1) {
        this.f_6048602 = var1;
    }

    public boolean matchesNode(Map<JsonStringNode, JsonNode> var1) {
        return var1.containsKey(this.f_6048602);
    }

    @Override
    public String shortForm() {
        return "\"" + this.f_6048602.getText() + "\"";
    }

    public JsonNode typeSafeApplyTo(Map<JsonStringNode, JsonNode> var1) {
        return (JsonNode)var1.get(this.f_6048602);
    }

    @Override
    public String toString() {
        return "a field called [\"" + this.f_6048602.getText() + "\"]";
    }
}

