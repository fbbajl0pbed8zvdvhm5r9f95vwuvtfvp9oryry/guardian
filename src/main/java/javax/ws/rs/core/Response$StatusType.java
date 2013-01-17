package javax.ws.rs.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Response$StatusType {
    int getStatusCode();

    Response$Status$Family getFamily();

    String getReasonPhrase();
}

