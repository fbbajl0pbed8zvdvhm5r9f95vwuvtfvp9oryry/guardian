package javax.ws.rs.core;

import java.net.URI;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface UriInfo {
    String getPath();

    String getPath(boolean bl);

    List<PathSegment> getPathSegments();

    List<PathSegment> getPathSegments(boolean bl);

    URI getRequestUri();

    UriBuilder getRequestUriBuilder();

    URI getAbsolutePath();

    UriBuilder getAbsolutePathBuilder();

    URI getBaseUri();

    UriBuilder getBaseUriBuilder();

    MultivaluedMap<String, String> getPathParameters();

    MultivaluedMap<String, String> getPathParameters(boolean bl);

    MultivaluedMap<String, String> getQueryParameters();

    MultivaluedMap<String, String> getQueryParameters(boolean bl);

    List<String> getMatchedURIs();

    List<String> getMatchedURIs(boolean bl);

    List<Object> getMatchedResources();
}

