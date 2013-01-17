package javax.ws.rs.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum Response$Status implements Response$StatusType {
    OK(200, "OK"),
    CREATED(201, "Created"),
    ACCEPTED(202, "Accepted"),
    NO_CONTENT(204, "No Content"),
    MOVED_PERMANENTLY(301, "Moved Permanently"),
    SEE_OTHER(303, "See Other"),
    NOT_MODIFIED(304, "Not Modified"),
    TEMPORARY_REDIRECT(307, "Temporary Redirect"),
    BAD_REQUEST(400, "Bad Request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Not Found"),
    NOT_ACCEPTABLE(406, "Not Acceptable"),
    CONFLICT(409, "Conflict"),
    GONE(410, "Gone"),
    PRECONDITION_FAILED(412, "Precondition Failed"),
    UNSUPPORTED_MEDIA_TYPE(415, "Unsupported Media Type"),
    INTERNAL_SERVER_ERROR(500, "Internal Server Error"),
    SERVICE_UNAVAILABLE(503, "Service Unavailable");

    private final int code;
    private final String reason;
    private Response$Status$Family family;

    Response$Status(int var3, String var4) {
        this.code = var3;
        this.reason = var4;
        switch (this.code / 100) {
            case 1:
                this.family = Response$Status$Family.INFORMATIONAL;
                break;
            case 2:
                this.family = Response$Status$Family.SUCCESSFUL;
                break;
            case 3:
                this.family = Response$Status$Family.REDIRECTION;
                break;
            case 4:
                this.family = Response$Status$Family.CLIENT_ERROR;
                break;
            case 5:
                this.family = Response$Status$Family.SERVER_ERROR;
                break;
            default:
                this.family = Response$Status$Family.OTHER;
        }
    }

    @Override
    public Response$Status$Family getFamily() {
        return this.family;
    }

    @Override
    public int getStatusCode() {
        return this.code;
    }

    @Override
    public String getReasonPhrase() {
        return this.toString();
    }

    @Override
    public String toString() {
        return this.reason;
    }

    public static Response$Status fromStatusCode(int var0) {
        for (Response$Status var4 : values()) {
            if (var4.code == var0) {
                return var4;
            }
        }

        return null;
    }
}

