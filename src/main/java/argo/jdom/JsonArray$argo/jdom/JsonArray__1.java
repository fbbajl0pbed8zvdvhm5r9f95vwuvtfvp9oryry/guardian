package argo.jdom.JsonArray$argo.jdom;

import argo.jdom.JsonNode;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonArray__1 extends ArrayList<JsonNode> {
    JsonArray__1(Iterable var1) {
        this.f_2787159 = var1;

        for (JsonNode var3 : this.f_2787159) {
            this.add(var3);
        }
    }
}

