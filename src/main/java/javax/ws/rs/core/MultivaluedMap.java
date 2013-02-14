package javax.ws.rs.core;

import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface MultivaluedMap<K, V> extends Map<K, List<V>> {
    void putSingle(K object, V object2);

    void add(K object, V object2);

    V getFirst(K object);
}

