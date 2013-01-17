package javax.ws.rs.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UriBuilderException extends RuntimeException {
    private static final long serialVersionUID = 956255913370721193L;

    public UriBuilderException() {
    }

    public UriBuilderException(String var1) {
        super(var1);
    }

    public UriBuilderException(String var1, Throwable var2) {
        super(var1, var2);
    }

    public UriBuilderException(Throwable var1) {
        super(var1);
    }
}

