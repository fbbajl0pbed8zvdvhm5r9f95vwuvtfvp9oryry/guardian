package argo.jdom.JsonListenerToJdomAdapter$argo.jdom;

import argo.jdom.JsonFieldBuilder;
import argo.jdom.JsonListenerToJdomAdapter;
import argo.jdom.JsonNodeBuilder;
import argo.jdom.JsonObjectNodeBuilder;
import argo.jdom.NodeContainer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class JsonListenerToJdomAdapter__2 implements NodeContainer {
    JsonListenerToJdomAdapter__2(JsonListenerToJdomAdapter var1, JsonObjectNodeBuilder var2) {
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

