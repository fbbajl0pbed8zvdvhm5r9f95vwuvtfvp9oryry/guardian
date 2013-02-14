package javax.ws.rs.core;

import java.net.URI;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.ws.rs.ext.RuntimeDelegate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Response$ResponseBuilder {
    protected Response$ResponseBuilder() {
    }

    protected static Response$ResponseBuilder newInstance() {
        return RuntimeDelegate.getInstance().createResponseBuilder();
    }

    public abstract Response build();

    public abstract Response$ResponseBuilder clone();

    public abstract Response$ResponseBuilder status(int i);

    public Response$ResponseBuilder status(Response$StatusType var1) {
        if (var1 == null) {
            throw new IllegalArgumentException();
        } else {
            return this.status(var1.getStatusCode());
        }
    }

    public Response$ResponseBuilder status(Response$Status var1) {
        return this.status((Response$StatusType)var1);
    }

    public abstract Response$ResponseBuilder entity(Object object);

    public abstract Response$ResponseBuilder type(MediaType mediaType);

    public abstract Response$ResponseBuilder type(String string);

    public abstract Response$ResponseBuilder variant(Variant variant);

    public abstract Response$ResponseBuilder variants(List<Variant> list);

    public abstract Response$ResponseBuilder language(String string);

    public abstract Response$ResponseBuilder language(Locale locale);

    public abstract Response$ResponseBuilder location(URI uRI);

    public abstract Response$ResponseBuilder contentLocation(URI uRI);

    public abstract Response$ResponseBuilder tag(EntityTag entityTag);

    public abstract Response$ResponseBuilder tag(String string);

    public abstract Response$ResponseBuilder lastModified(Date date);

    public abstract Response$ResponseBuilder cacheControl(CacheControl cacheControl);

    public abstract Response$ResponseBuilder expires(Date date);

    public abstract Response$ResponseBuilder header(String string, Object object);

    public abstract Response$ResponseBuilder cookie(NewCookie... newCookies);
}

