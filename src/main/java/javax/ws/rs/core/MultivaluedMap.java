package javax.ws.rs.core;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface MultivaluedMap extends Map {
    void putSingle(Object object, Object object2);

    void add(Object object, Object object2);

    Object getFirst(Object object);
}

