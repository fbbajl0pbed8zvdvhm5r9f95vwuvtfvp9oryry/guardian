package javax.ws.rs.core;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class MediaType$1 implements Comparator<String> {
    MediaType$1(MediaType var1) {
        this.this$0 = var1;
    }

    public int compare(String var1, String var2) {
        return var1.compareToIgnoreCase(var2);
    }
}

