package javax.ws.rs.core;

import java.security.Principal;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface SecurityContext {
    String BASIC_AUTH = "BASIC";
    String CLIENT_CERT_AUTH = "CLIENT_CERT";
    String DIGEST_AUTH = "DIGEST";
    String FORM_AUTH = "FORM";

    Principal getUserPrincipal();

    boolean isUserInRole(String string);

    boolean isSecure();

    String getAuthenticationScheme();
}

