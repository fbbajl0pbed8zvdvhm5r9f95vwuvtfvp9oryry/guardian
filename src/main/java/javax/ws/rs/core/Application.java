package javax.ws.rs.core;

import java.util.Collections;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Application {
    private static final Set emptyObjectSet = Collections.emptySet();
    private static final Set emptyClassSet = Collections.emptySet();

    public Set getClasses() {
        return emptyClassSet;
    }

    public Set getSingletons() {
        return emptyObjectSet;
    }
}

