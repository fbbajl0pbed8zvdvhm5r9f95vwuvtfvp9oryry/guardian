package javax.ws.rs.core;

import java.net.URI;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Response {
    protected Response() {
    }

    public abstract Object getEntity();

    public abstract int getStatus();

    public abstract MultivaluedMap<String, Object> getMetadata();

    public static Response$ResponseBuilder fromResponse(Response var0) {
        Response$ResponseBuilder var1 = status(var0.getStatus());
        var1.entity(var0.getEntity());

        for (String var3 : var0.getMetadata().keySet()) {
            for (Object var6 : var0.getMetadata().get(var3)) {
                var1.header(var3, var6);
            }
        }

        return var1;
    }

    public static Response$ResponseBuilder status(Response$StatusType var0) {
        Response$ResponseBuilder var1 = Response$ResponseBuilder.newInstance();
        var1.status(var0);
        return var1;
    }

    public static Response$ResponseBuilder status(Response$Status var0) {
        return status((Response$StatusType)var0);
    }

    public static Response$ResponseBuilder status(int var0) {
        Response$ResponseBuilder var1 = Response$ResponseBuilder.newInstance();
        var1.status(var0);
        return var1;
    }

    public static Response$ResponseBuilder ok() {
        return status(Response$Status.OK);
    }

    public static Response$ResponseBuilder ok(Object var0) {
        Response$ResponseBuilder var1 = ok();
        var1.entity(var0);
        return var1;
    }

    public static Response$ResponseBuilder ok(Object var0, MediaType var1) {
        Response$ResponseBuilder var2 = ok();
        var2.entity(var0);
        var2.type(var1);
        return var2;
    }

    public static Response$ResponseBuilder ok(Object var0, String var1) {
        Response$ResponseBuilder var2 = ok();
        var2.entity(var0);
        var2.type(var1);
        return var2;
    }

    public static Response$ResponseBuilder ok(Object var0, Variant var1) {
        Response$ResponseBuilder var2 = ok();
        var2.entity(var0);
        var2.variant(var1);
        return var2;
    }

    public static Response$ResponseBuilder serverError() {
        return status(Response$Status.INTERNAL_SERVER_ERROR);
    }

    public static Response$ResponseBuilder created(URI var0) {
        return status(Response$Status.CREATED).location(var0);
    }

    public static Response$ResponseBuilder noContent() {
        return status(Response$Status.NO_CONTENT);
    }

    public static Response$ResponseBuilder notModified() {
        return status(Response$Status.NOT_MODIFIED);
    }

    public static Response$ResponseBuilder notModified(EntityTag var0) {
        Response$ResponseBuilder var1 = notModified();
        var1.tag(var0);
        return var1;
    }

    public static Response$ResponseBuilder notModified(String var0) {
        Response$ResponseBuilder var1 = notModified();
        var1.tag(var0);
        return var1;
    }

    public static Response$ResponseBuilder seeOther(URI var0) {
        return status(Response$Status.SEE_OTHER).location(var0);
    }

    public static Response$ResponseBuilder temporaryRedirect(URI var0) {
        return status(Response$Status.TEMPORARY_REDIRECT).location(var0);
    }

    public static Response$ResponseBuilder notAcceptable(List<Variant> var0) {
        return status(Response$Status.NOT_ACCEPTABLE).variants(var0);
    }
}

