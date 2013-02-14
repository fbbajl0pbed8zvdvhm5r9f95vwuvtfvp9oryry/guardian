package argo.jdom.JsonNodeSelectors$argo.jdom;

import argo.jdom.JsonNode;
import argo.jdom.LeafFunctor;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__4 extends LeafFunctor<List<JsonNode>, JsonNode> {
    JsonNodeSelectors__4(int var1) {
        this.f_0140968 = var1;
    }

    public boolean matchesNode(List<JsonNode> var1) {
        return var1.size() > this.f_0140968;
    }

    @Override
    public String shortForm() {
        return Integer.toString(this.f_0140968);
    }

    public JsonNode typeSafeApplyTo(List<JsonNode> var1) {
        return (JsonNode)var1.get(this.f_0140968);
    }

    @Override
    public String toString() {
        return "an element at index [" + this.f_0140968 + "]";
    }
}

