package javax.ws.rs.core;

import java.util.Date;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Request {
    String getMethod();

    Variant selectVariant(List<Variant> list);

    Response$ResponseBuilder evaluatePreconditions(EntityTag entityTag);

    Response$ResponseBuilder evaluatePreconditions(Date date);

    Response$ResponseBuilder evaluatePreconditions(Date date, EntityTag entityTag);

    Response$ResponseBuilder evaluatePreconditions();
}

