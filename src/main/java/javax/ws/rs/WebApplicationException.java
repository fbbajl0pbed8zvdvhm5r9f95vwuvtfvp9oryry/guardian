package javax.ws.rs;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response$Status;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class WebApplicationException extends RuntimeException {
    private static final long serialVersionUID = 11660101L;
    private Response response;

    public WebApplicationException() {
        this(null, Response$Status.INTERNAL_SERVER_ERROR);
    }

    public WebApplicationException(Response var1) {
        this(null, var1);
    }

    public WebApplicationException(int var1) {
        this(null, var1);
    }

    public WebApplicationException(Response$Status var1) {
        this(null, var1);
    }

    public WebApplicationException(Throwable var1) {
        this(var1, Response$Status.INTERNAL_SERVER_ERROR);
    }

    public WebApplicationException(Throwable var1, Response var2) {
        super(var1);
        if (var2 == null) {
            this.response = Response.serverError().build();
        } else {
            this.response = var2;
        }
    }

    public WebApplicationException(Throwable var1, int var2) {
        this(var1, Response.status(var2).build());
    }

    public WebApplicationException(Throwable var1, Response$Status var2) {
        this(var1, Response.status(var2).build());
    }

    public Response getResponse() {
        return this.response;
    }
}

