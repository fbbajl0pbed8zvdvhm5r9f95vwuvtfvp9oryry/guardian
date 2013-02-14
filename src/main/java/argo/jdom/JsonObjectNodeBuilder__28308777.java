package argo.jdom;

import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class JsonObjectNodeBuilder__28308777 extends HashMap<JsonStringNode, JsonNode> {
    JsonObjectNodeBuilder__28308777(JsonObjectNodeBuilder var1) {
        this.f_02936450 = var1;

        for (JsonFieldBuilder var3 : JsonObjectNodeBuilder.m_68914506(this.f_02936450)) {
            this.put(var3.buildKey(), var3.buildValue());
        }
    }
}

