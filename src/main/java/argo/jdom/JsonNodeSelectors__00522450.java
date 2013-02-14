package argo.jdom;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__00522450 extends LeafFunctor<List<JsonNode>, JsonNode> {
    JsonNodeSelectors__00522450(int var1) {
        this.f_09884479 = var1;
    }

    public boolean matchesNode(List<JsonNode> var1) {
        return var1.size() > this.f_09884479;
    }

    @Override
    public String shortForm() {
        return Integer.toString(this.f_09884479);
    }

    public JsonNode typeSafeApplyTo(List<JsonNode> var1) {
        return (JsonNode)var1.get(this.f_09884479);
    }

    @Override
    public String toString() {
        return "an element at index [" + this.f_09884479 + "]";
    }
}

