package javax.ws.rs.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface PathSegment {
    String getPath();

    MultivaluedMap<String, String> getMatrixParameters();
}

