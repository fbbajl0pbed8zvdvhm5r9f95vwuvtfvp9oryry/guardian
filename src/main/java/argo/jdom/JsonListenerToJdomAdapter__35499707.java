package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class JsonListenerToJdomAdapter__35499707 implements NodeContainer {
    JsonListenerToJdomAdapter__35499707(JsonListenerToJdomAdapter var1, JsonFieldBuilder var2) {
        this.f_35350557 = var1;
        this.f_94718449 = var2;
    }

    @Override
    public void addNode(JsonNodeBuilder var1) {
        this.f_94718449.withValue(var1);
    }

    @Override
    public void addField(JsonFieldBuilder var1) {
        throw new RuntimeException("Coding failure in Argo:  Attempt to add a field to a field.");
    }
}

