package javax.ws.rs.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.ext.RuntimeDelegate;
import javax.ws.rs.ext.RuntimeDelegate$HeaderDelegate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CacheControl {
    private boolean _private;
    private List<String> privateFields;
    private boolean noCache;
    private List<String> noCacheFields;
    private boolean noStore;
    private boolean noTransform;
    private boolean mustRevalidate;
    private boolean proxyRevalidate;
    private int maxAge = -1;
    private int sMaxAge = -1;
    private Map<String, String> cacheExtension;
    private static final RuntimeDelegate$HeaderDelegate<CacheControl> delegate = RuntimeDelegate.getInstance().createHeaderDelegate(CacheControl.class);

    public CacheControl() {
        this._private = false;
        this.noCache = false;
        this.noStore = false;
        this.noTransform = true;
        this.mustRevalidate = false;
        this.proxyRevalidate = false;
    }

    public static CacheControl valueOf(String var0) {
        return delegate.fromString(var0);
    }

    public boolean isMustRevalidate() {
        return this.mustRevalidate;
    }

    public void setMustRevalidate(boolean var1) {
        this.mustRevalidate = var1;
    }

    public boolean isProxyRevalidate() {
        return this.proxyRevalidate;
    }

    public void setProxyRevalidate(boolean var1) {
        this.proxyRevalidate = var1;
    }

    public int getMaxAge() {
        return this.maxAge;
    }

    public void setMaxAge(int var1) {
        this.maxAge = var1;
    }

    public int getSMaxAge() {
        return this.sMaxAge;
    }

    public void setSMaxAge(int var1) {
        this.sMaxAge = var1;
    }

    public List<String> getNoCacheFields() {
        if (this.noCacheFields == null) {
            this.noCacheFields = new ArrayList<>();
        }

        return this.noCacheFields;
    }

    public void setNoCache(boolean var1) {
        this.noCache = var1;
    }

    public boolean isNoCache() {
        return this.noCache;
    }

    public boolean isPrivate() {
        return this._private;
    }

    public List<String> getPrivateFields() {
        if (this.privateFields == null) {
            this.privateFields = new ArrayList<>();
        }

        return this.privateFields;
    }

    public void setPrivate(boolean var1) {
        this._private = var1;
    }

    public boolean isNoTransform() {
        return this.noTransform;
    }

    public void setNoTransform(boolean var1) {
        this.noTransform = var1;
    }

    public boolean isNoStore() {
        return this.noStore;
    }

    public void setNoStore(boolean var1) {
        this.noStore = var1;
    }

    public Map<String, String> getCacheExtension() {
        if (this.cacheExtension == null) {
            this.cacheExtension = new HashMap<>();
        }

        return this.cacheExtension;
    }

    @Override
    public String toString() {
        return delegate.toString(this);
    }

    @Override
    public int hashCode() {
        int var1 = 7;
        var1 = 41 * var1 + (this._private ? 1 : 0);
        var1 = 41 * var1 + (this.privateFields != null ? this.privateFields.hashCode() : 0);
        var1 = 41 * var1 + (this.noCache ? 1 : 0);
        var1 = 41 * var1 + (this.noCacheFields != null ? this.noCacheFields.hashCode() : 0);
        var1 = 41 * var1 + (this.noStore ? 1 : 0);
        var1 = 41 * var1 + (this.noTransform ? 1 : 0);
        var1 = 41 * var1 + (this.mustRevalidate ? 1 : 0);
        var1 = 41 * var1 + (this.proxyRevalidate ? 1 : 0);
        var1 = 41 * var1 + this.maxAge;
        var1 = 41 * var1 + this.sMaxAge;
        return 41 * var1 + (this.cacheExtension != null ? this.cacheExtension.hashCode() : 0);
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == null) {
            return false;
        }

        if (this.getClass() != var1.getClass()) {
            return false;
        }

        CacheControl var2 = (CacheControl)var1;
        if (this._private != var2._private) {
            return false;
        }

        if (this.privateFields == var2.privateFields || this.privateFields != null && this.privateFields.equals(var2.privateFields)) {
            if (this.noCache != var2.noCache) {
                return false;
            }

            if (this.noCacheFields == var2.noCacheFields || this.noCacheFields != null && this.noCacheFields.equals(var2.noCacheFields)) {
                if (this.noStore != var2.noStore) {
                    return false;
                } else if (this.noTransform != var2.noTransform) {
                    return false;
                } else if (this.mustRevalidate != var2.mustRevalidate) {
                    return false;
                } else if (this.proxyRevalidate != var2.proxyRevalidate) {
                    return false;
                } else if (this.maxAge != var2.maxAge) {
                    return false;
                } else {
                    return this.sMaxAge != var2.sMaxAge
                        ? false
                        : this.cacheExtension == var2.cacheExtension || this.cacheExtension != null && this.cacheExtension.equals(var2.cacheExtension);
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}

