package javax.ws.rs.core;

import javax.ws.rs.ext.RuntimeDelegate;
import javax.ws.rs.ext.RuntimeDelegate$HeaderDelegate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Cookie {
    public static final int DEFAULT_VERSION = 1;
    private static final RuntimeDelegate$HeaderDelegate delegate = RuntimeDelegate.getInstance().createHeaderDelegate(Cookie.class);
    private String name;
    private String value;
    private int version;
    private String path;
    private String domain;

    public Cookie(String var1, String var2, String var3, String var4, int var5) {
        if (var1 == null) {
            throw new IllegalArgumentException("name==null");
        }

        this.name = var1;
        this.value = var2;
        this.version = var5;
        this.domain = var4;
        this.path = var3;
    }

    public Cookie(String var1, String var2, String var3, String var4) {
        this(var1, var2, var3, var4, 1);
    }

    public Cookie(String var1, String var2) {
        this(var1, var2, null, null);
    }

    public static Cookie valueOf(String var0) {
        return (Cookie)delegate.fromString(var0);
    }

    public String getName() {
        return this.name;
    }

    public String getValue() {
        return this.value;
    }

    public int getVersion() {
        return this.version;
    }

    public String getDomain() {
        return this.domain;
    }

    public String getPath() {
        return this.path;
    }

    @Override
    public String toString() {
        return delegate.toString(this);
    }

    @Override
    public int hashCode() {
        int var1 = 7;
        var1 = 97 * var1 + (this.name != null ? this.name.hashCode() : 0);
        var1 = 97 * var1 + (this.value != null ? this.value.hashCode() : 0);
        var1 = 97 * var1 + this.version;
        var1 = 97 * var1 + (this.path != null ? this.path.hashCode() : 0);
        return 97 * var1 + (this.domain != null ? this.domain.hashCode() : 0);
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == null) {
            return false;
        }

        if (this.getClass() != var1.getClass()) {
            return false;
        }

        Cookie var2 = (Cookie)var1;
        if (this.name == var2.name || this.name != null && this.name.equals(var2.name)) {
            if (this.value == var2.value || this.value != null && this.value.equals(var2.value)) {
                if (this.version != var2.version) {
                    return false;
                } else {
                    return this.path == var2.path || this.path != null && this.path.equals(var2.path)
                        ? this.domain == var2.domain || this.domain != null && this.domain.equals(var2.domain)
                        : false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}

