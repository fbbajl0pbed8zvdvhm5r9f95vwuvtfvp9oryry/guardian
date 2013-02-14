package javax.ws.rs.ext;

import java.lang.reflect.ReflectPermission;
import java.net.URL;
import javax.ws.rs.core.Application;
import javax.ws.rs.core.Response$ResponseBuilder;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.Variant$VariantListBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class RuntimeDelegate {
    public static final String JAXRS_RUNTIME_DELEGATE_PROPERTY = "javax.ws.rs.ext.RuntimeDelegate";
    private static final String JAXRS_DEFAULT_RUNTIME_DELEGATE = "com.sun.ws.rs.ext.RuntimeDelegateImpl";
    private static ReflectPermission rp = new ReflectPermission("suppressAccessChecks");
    private static volatile RuntimeDelegate rd;

    protected RuntimeDelegate() {
    }

    public static RuntimeDelegate getInstance() {
        RuntimeDelegate var0 = rd;
        if (var0 == null) {
            synchronized (RuntimeDelegate.class) {
                var0 = rd;
                if (var0 == null) {
                    rd = var0 = findDelegate();
                }
            }
        }

        return var0;
    }

    private static RuntimeDelegate findDelegate() {
        try {
            Object var0 = FactoryFinder.find("javax.ws.rs.ext.RuntimeDelegate", "com.sun.ws.rs.ext.RuntimeDelegateImpl");
            if (!(var0 instanceof RuntimeDelegate)) {
                Class<RuntimeDelegate> var1 = RuntimeDelegate.class;
                String var2 = var1.getName().replace('.', '/') + ".class";
                ClassLoader var3 = var1.getClassLoader();
                if (var3 == null) {
                    var3 = ClassLoader.getSystemClassLoader();
                }

                URL var4 = var3.getResource(var2);
                throw new LinkageError("ClassCastException: attempting to cast" + var0.getClass().getClassLoader().getResource(var2) + "to" + var4.toString());
            } else {
                return (RuntimeDelegate)var0;
            }
        } catch (Exception var5) {
            throw new RuntimeException(var5);
        }
    }

    public static void setInstance(RuntimeDelegate var0) {
        SecurityManager var1 = System.getSecurityManager();
        if (var1 != null) {
            var1.checkPermission(rp);
        }

        synchronized (RuntimeDelegate.class) {
            rd = var0;
        }
    }

    public abstract UriBuilder createUriBuilder();

    public abstract Response$ResponseBuilder createResponseBuilder();

    public abstract Variant$VariantListBuilder createVariantListBuilder();

    public abstract <T> T createEndpoint(Application application, Class<T> class_);

    public abstract <T> RuntimeDelegate$HeaderDelegate<T> createHeaderDelegate(Class<T> class_);
}

