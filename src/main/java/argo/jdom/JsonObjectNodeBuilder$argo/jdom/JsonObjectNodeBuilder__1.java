package argo.jdom.JsonObjectNodeBuilder$argo.jdom;

import argo.jdom.JsonFieldBuilder;
import argo.jdom.JsonNode;
import argo.jdom.JsonObjectNodeBuilder;
import argo.jdom.JsonStringNode;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class JsonObjectNodeBuilder__1 extends HashMap<JsonStringNode, JsonNode> {
    JsonObjectNodeBuilder__1(JsonObjectNodeBuilder var1) {
        this.f_6669128 = var1;

        for (JsonFieldBuilder var3 : JsonObjectNodeBuilder.m_7178648(this.f_6669128)) {
            this.put(var3.buildKey(), var3.buildValue());
        }
    }
}

