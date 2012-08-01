package argo.jdom;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonArray__5870653 extends ArrayList {
    JsonArray__5870653(Iterable var1) {
        this.f_2787159 = var1;

        for (JsonNode var3 : this.f_2787159) {
            this.add(var3);
        }
    }
}

