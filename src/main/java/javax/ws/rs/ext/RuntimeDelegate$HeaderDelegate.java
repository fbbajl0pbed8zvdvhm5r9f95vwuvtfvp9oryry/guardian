package javax.ws.rs.ext;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface RuntimeDelegate$HeaderDelegate<T> {
    T fromString(String string);

    String toString(T object);
}

