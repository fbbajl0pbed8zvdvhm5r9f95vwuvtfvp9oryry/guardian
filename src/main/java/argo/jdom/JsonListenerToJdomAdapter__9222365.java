package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class JsonListenerToJdomAdapter__9222365 implements NodeContainer {
    JsonListenerToJdomAdapter__9222365(JsonListenerToJdomAdapter var1, JsonFieldBuilder var2) {
        this.f_5355950 = var1;
        this.f_1513989 = var2;
    }

    @Override
    public void addNode(JsonNodeBuilder var1) {
        this.f_1513989.withValue(var1);
    }

    @Override
    public void addField(JsonFieldBuilder var1) {
        throw new RuntimeException("Coding failure in Argo:  Attempt to add a field to a field.");
    }
}

