package javax.ws.rs.ext;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ContextResolver {
    Object getContext(Class class_);
}

