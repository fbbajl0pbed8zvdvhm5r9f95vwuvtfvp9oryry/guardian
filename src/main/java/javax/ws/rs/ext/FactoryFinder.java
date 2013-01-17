package javax.ws.rs.ext;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.AccessController;
import java.util.Properties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class FactoryFinder {
    static ClassLoader getContextClassLoader() {
        return AccessController.doPrivileged(new FactoryFinder$1());
    }

    private static Object newInstance(String var0, ClassLoader var1) {
        try {
            Class var2;
            if (var1 == null) {
                var2 = Class.forName(var0);
            } else {
                try {
                    var2 = Class.forName(var0, false, var1);
                } catch (ClassNotFoundException var4) {
                    var2 = Class.forName(var0);
                }
            }

            return var2.newInstance();
        } catch (ClassNotFoundException var5) {
            throw var5;
        } catch (Exception var6) {
            throw new ClassNotFoundException("Provider " + var0 + " could not be instantiated: " + var6, var6);
        }
    }

    static Object find(String var0, String var1) {
        ClassLoader var2 = getContextClassLoader();
        String var3 = "META-INF/services/" + var0;

        try {
            InputStream var4;
            if (var2 == null) {
                var4 = ClassLoader.getSystemResourceAsStream(var3);
            } else {
                var4 = var2.getResourceAsStream(var3);
            }

            if (var4 != null) {
                BufferedReader var5 = new BufferedReader(new InputStreamReader(var4, "UTF-8"));
                String var6 = var5.readLine();
                var5.close();
                if (var6 != null && !"".equals(var6)) {
                    return newInstance(var6, var2);
                }
            }
        } catch (Exception var11) {
        }

        try {
            String var12 = System.getProperty("java.home");
            String var14 = var12 + File.separator + "lib" + File.separator + "jaxrs.properties";
            File var15 = new File(var14);
            if (var15.exists()) {
                Properties var7 = new Properties();
                var7.load(new FileInputStream(var15));
                String var8 = var7.getProperty(var0);
                return newInstance(var8, var2);
            }
        } catch (Exception var10) {
        }

        try {
            String var13 = System.getProperty(var0);
            if (var13 != null) {
                return newInstance(var13, var2);
            }
        } catch (SecurityException var9) {
        }

        if (var1 == null) {
            throw new ClassNotFoundException("Provider for " + var0 + " cannot be found", null);
        } else {
            return newInstance(var1, var2);
        }
    }
}

