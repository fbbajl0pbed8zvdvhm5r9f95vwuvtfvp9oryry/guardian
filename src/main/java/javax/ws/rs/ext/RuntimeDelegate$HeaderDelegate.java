package javax.ws.rs.ext;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface RuntimeDelegate$HeaderDelegate {
    Object fromString(String string);

    String toString(Object object);
}

