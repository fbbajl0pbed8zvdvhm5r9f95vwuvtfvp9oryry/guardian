package com.fasterxml.jackson.core.util;

import com.fasterxml.jackson.core.Version;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Properties;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VersionUtil {
    public static final String VERSION_FILE = "VERSION.txt";
    private static final Pattern VERSION_SEPARATOR = Pattern.compile("[-_./;:]");
    private final Version _version;

    public VersionUtil() {
        Version var1 = null;

        try {
            var1 = versionFor(this.getClass());
        } catch (Exception var3) {
            System.err.println("ERROR: Failed to load Version information for bundle (via " + this.getClass().getName() + ").");
        }

        if (var1 == null) {
            var1 = Version.unknownVersion();
        }

        this._version = var1;
    }

    public Version version() {
        return this._version;
    }

    public static Version versionFor(Class<?> var0) {
        Version var2 = null;

        try {
            InputStream var1 = var0.getResourceAsStream("VERSION.txt");
            if (var1 != null) {
                try {
                    BufferedReader var3 = new BufferedReader(new InputStreamReader(var1, "UTF-8"));
                    String var4 = null;
                    String var5 = null;
                    String var6 = var3.readLine();
                    if (var6 != null) {
                        var4 = var3.readLine();
                        if (var4 != null) {
                            var4 = var4.trim();
                            var5 = var3.readLine();
                            if (var5 != null) {
                                var5 = var5.trim();
                            }
                        }
                    }

                    var2 = parseVersion(var6, var4, var5);
                } finally {
                    try {
                        var1.close();
                    } catch (IOException var13) {
                        throw new RuntimeException(var13);
                    }
                }
            }
        } catch (IOException var15) {
        }

        return var2 == null ? Version.unknownVersion() : var2;
    }

    public static Version mavenVersionFor(ClassLoader var0, String var1, String var2) {
        InputStream var3 = var0.getResourceAsStream("META-INF/maven/" + var1.replaceAll("\\.", "/") + "/" + var2 + "/pom.properties");
        if (var3 != null) {
            try {
                Properties var4 = new Properties();
                var4.load(var3);
                String var5 = var4.getProperty("version");
                String var6 = var4.getProperty("artifactId");
                String var7 = var4.getProperty("groupId");
                return parseVersion(var5, var7, var6);
            } catch (IOException var18) {
            } finally {
                try {
                    var3.close();
                } catch (IOException var17) {
                }
            }
        }

        return Version.unknownVersion();
    }

    @Deprecated
    public static Version parseVersion(String var0) {
        return parseVersion(var0, null, null);
    }

    public static Version parseVersion(String var0, String var1, String var2) {
        if (var0 == null) {
            return null;
        }

        var0 = var0.trim();
        if (var0.length() == 0) {
            return null;
        }

        String[] var3 = VERSION_SEPARATOR.split(var0);
        int var4 = parseVersionPart(var3[0]);
        int var5 = var3.length > 1 ? parseVersionPart(var3[1]) : 0;
        int var6 = var3.length > 2 ? parseVersionPart(var3[2]) : 0;
        String var7 = var3.length > 3 ? var3[3] : null;
        return new Version(var4, var5, var6, var7, var1, var2);
    }

    protected static int parseVersionPart(String var0) {
        var0 = var0.toString();
        int var1 = var0.length();
        int var2 = 0;

        for (int var3 = 0; var3 < var1; var3++) {
            char var4 = var0.charAt(var3);
            if (var4 > '9' || var4 < '0') {
                break;
            }

            var2 = var2 * 10 + (var4 - '0');
        }

        return var2;
    }
}

