package javax.ws.rs.core;

import java.lang.reflect.Method;
import java.net.URI;
import java.util.Map;
import javax.ws.rs.ext.RuntimeDelegate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UriBuilder {
    protected UriBuilder() {
    }

    protected static UriBuilder newInstance() {
        return RuntimeDelegate.getInstance().createUriBuilder();
    }

    public static UriBuilder fromUri(URI var0) {
        UriBuilder var1 = newInstance();
        var1.uri(var0);
        return var1;
    }

    public static UriBuilder fromUri(String var0) {
        URI var1;
        try {
            var1 = URI.create(var0);
        } catch (NullPointerException var3) {
            throw new IllegalArgumentException(var3.getMessage(), var3);
        }

        return fromUri(var1);
    }

    public static UriBuilder fromPath(String var0) {
        UriBuilder var1 = newInstance();
        var1.path(var0);
        return var1;
    }

    public static UriBuilder fromResource(Class<?> var0) {
        UriBuilder var1 = newInstance();
        var1.path(var0);
        return var1;
    }

    public abstract UriBuilder clone();

    public abstract UriBuilder uri(URI uRI);

    public abstract UriBuilder scheme(String string);

    public abstract UriBuilder schemeSpecificPart(String string);

    public abstract UriBuilder userInfo(String string);

    public abstract UriBuilder host(String string);

    public abstract UriBuilder port(int i);

    public abstract UriBuilder replacePath(String string);

    public abstract UriBuilder path(String string);

    public abstract UriBuilder path(Class class_);

    public abstract UriBuilder path(Class class_, String string);

    public abstract UriBuilder path(Method method);

    public abstract UriBuilder segment(String... strings);

    public abstract UriBuilder replaceMatrix(String string);

    public abstract UriBuilder matrixParam(String string, Object... objects);

    public abstract UriBuilder replaceMatrixParam(String string, Object... objects);

    public abstract UriBuilder replaceQuery(String string);

    public abstract UriBuilder queryParam(String string, Object... objects);

    public abstract UriBuilder replaceQueryParam(String string, Object... objects);

    public abstract UriBuilder fragment(String string);

    public abstract URI buildFromMap(Map<String, ? extends Object> map);

    public abstract URI buildFromEncodedMap(Map<String, ? extends Object> map);

    public abstract URI build(Object... objects);

    public abstract URI buildFromEncoded(Object... objects);
}

