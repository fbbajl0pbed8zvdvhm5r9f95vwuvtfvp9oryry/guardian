package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class JsonListenerToJdomAdapter__5559271 implements NodeContainer {
    JsonListenerToJdomAdapter__5559271(JsonListenerToJdomAdapter var1, JsonObjectNodeBuilder var2) {
        this.f_3598890 = var1;
        this.f_0544473 = var2;
    }

    @Override
    public void addNode(JsonNodeBuilder var1) {
        throw new RuntimeException("Coding failure in Argo:  Attempt to add a node to an object.");
    }

    @Override
    public void addField(JsonFieldBuilder var1) {
        this.f_0544473.withField(var1);
    }
}

