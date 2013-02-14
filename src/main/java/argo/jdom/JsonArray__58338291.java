package argo.jdom;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonArray__58338291 extends ArrayList<JsonNode> {
    JsonArray__58338291(Iterable var1) {
        this.f_49418043 = var1;

        for (JsonNode var3 : this.f_49418043) {
            this.add(var3);
        }
    }
}

