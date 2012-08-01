package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class JsonListenerToJdomAdapter__93410249 implements NodeContainer {
    JsonListenerToJdomAdapter__93410249(JsonListenerToJdomAdapter var1, JsonArrayNodeBuilder var2) {
        this.f_72741273 = var1;
        this.f_92854930 = var2;
    }

    @Override
    public void addNode(JsonNodeBuilder var1) {
        this.f_92854930.withElement(var1);
    }

    @Override
    public void addField(JsonFieldBuilder var1) {
        throw new RuntimeException("Coding failure in Argo:  Attempt to add a field to an array.");
    }
}

