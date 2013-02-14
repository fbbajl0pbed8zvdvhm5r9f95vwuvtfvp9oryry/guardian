package argo.jdom.JsonListenerToJdomAdapter$argo.jdom;

import argo.jdom.JsonArrayNodeBuilder;
import argo.jdom.JsonFieldBuilder;
import argo.jdom.JsonListenerToJdomAdapter;
import argo.jdom.JsonNodeBuilder;
import argo.jdom.NodeContainer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class JsonListenerToJdomAdapter__1 implements NodeContainer {
    JsonListenerToJdomAdapter__1(JsonListenerToJdomAdapter var1, JsonArrayNodeBuilder var2) {
        this.f_7003059 = var1;
        this.f_9712731 = var2;
    }

    @Override
    public void addNode(JsonNodeBuilder var1) {
        this.f_9712731.withElement(var1);
    }

    @Override
    public void addField(JsonFieldBuilder var1) {
        throw new RuntimeException("Coding failure in Argo:  Attempt to add a field to an array.");
    }
}

