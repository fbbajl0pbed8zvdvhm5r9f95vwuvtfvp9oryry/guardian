package argo.jdom;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__2452333 extends LeafFunctor {
    JsonNodeSelectors__2452333(int var1) {
        this.f_0140968 = var1;
    }

    public boolean matchesNode(List var1) {
        return var1.size() > this.f_0140968;
    }

    @Override
    public String shortForm() {
        return Integer.toString(this.f_0140968);
    }

    public JsonNode typeSafeApplyTo(List var1) {
        return (JsonNode)var1.get(this.f_0140968);
    }

    @Override
    public String toString() {
        return "an element at index [" + this.f_0140968 + "]";
    }
}

