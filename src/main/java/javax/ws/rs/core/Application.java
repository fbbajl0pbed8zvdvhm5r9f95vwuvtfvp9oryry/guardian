package javax.ws.rs.core;

import java.util.Collections;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Application {
    private static final Set<Object> emptyObjectSet = Collections.emptySet();
    private static final Set<Class<?>> emptyClassSet = Collections.emptySet();

    public Set<Class<?>> getClasses() {
        return emptyClassSet;
    }

    public Set<Object> getSingletons() {
        return emptyObjectSet;
    }
}

