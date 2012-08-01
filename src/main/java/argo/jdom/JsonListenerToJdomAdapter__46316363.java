package argo.jdom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class JsonListenerToJdomAdapter__46316363 implements NodeContainer {
    JsonListenerToJdomAdapter__46316363(JsonListenerToJdomAdapter var1, JsonObjectNodeBuilder var2) {
        this.f_72711982 = var1;
        this.f_76978874 = var2;
    }

    @Override
    public void addNode(JsonNodeBuilder var1) {
        throw new RuntimeException("Coding failure in Argo:  Attempt to add a node to an object.");
    }

    @Override
    public void addField(JsonFieldBuilder var1) {
        this.f_76978874.withField(var1);
    }
}

