package javax.ws.rs.core;

import java.net.URI;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface UriInfo {
    String getPath();

    String getPath(boolean bl);

    List getPathSegments();

    List getPathSegments(boolean bl);

    URI getRequestUri();

    UriBuilder getRequestUriBuilder();

    URI getAbsolutePath();

    UriBuilder getAbsolutePathBuilder();

    URI getBaseUri();

    UriBuilder getBaseUriBuilder();

    MultivaluedMap getPathParameters();

    MultivaluedMap getPathParameters(boolean bl);

    MultivaluedMap getQueryParameters();

    MultivaluedMap getQueryParameters(boolean bl);

    List getMatchedURIs();

    List getMatchedURIs(boolean bl);

    List getMatchedResources();
}

