package argo.jdom;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonNodeSelectors__64730384 extends LeafFunctor {
    JsonNodeSelectors__64730384(JsonStringNode var1) {
        this.f_85796978 = var1;
    }

    public boolean matchesNode(Map var1) {
        return var1.containsKey(this.f_85796978);
    }

    @Override
    public String shortForm() {
        return "\"" + this.f_85796978.getText() + "\"";
    }

    public JsonNode typeSafeApplyTo(Map var1) {
        return (JsonNode)var1.get(this.f_85796978);
    }

    @Override
    public String toString() {
        return "a field called [\"" + this.f_85796978.getText() + "\"]";
    }
}

