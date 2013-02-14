package javax.ws.rs.ext;

import javax.ws.rs.core.Response;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ExceptionMapper<E extends Throwable> {
    Response toResponse(E throwable);
}

