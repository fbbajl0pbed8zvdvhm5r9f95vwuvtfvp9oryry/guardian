package javax.ws.rs.ext;

import java.security.PrivilegedAction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class FactoryFinder$1 implements PrivilegedAction<ClassLoader> {
    public ClassLoader run() {
        ClassLoader var1 = null;

        try {
            var1 = Thread.currentThread().getContextClassLoader();
        } catch (SecurityException var3) {
        }

        return var1;
    }
}

