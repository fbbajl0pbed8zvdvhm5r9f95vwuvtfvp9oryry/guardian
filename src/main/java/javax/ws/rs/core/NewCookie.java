package javax.ws.rs.core;

import javax.ws.rs.ext.RuntimeDelegate;
import javax.ws.rs.ext.RuntimeDelegate$HeaderDelegate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class NewCookie extends Cookie {
    public static final int DEFAULT_MAX_AGE = -1;
    private static final RuntimeDelegate$HeaderDelegate delegate = RuntimeDelegate.getInstance().createHeaderDelegate(NewCookie.class);
    private String comment = null;
    private int maxAge = -1;
    private boolean secure = false;

    public NewCookie(String var1, String var2) {
        super(var1, var2);
    }

    public NewCookie(String var1, String var2, String var3, String var4, String var5, int var6, boolean var7) {
        super(var1, var2, var3, var4);
        this.comment = var5;
        this.maxAge = var6;
        this.secure = var7;
    }

    public NewCookie(String var1, String var2, String var3, String var4, int var5, String var6, int var7, boolean var8) {
        super(var1, var2, var3, var4, var5);
        this.comment = var6;
        this.maxAge = var7;
        this.secure = var8;
    }

    public NewCookie(Cookie var1) {
        super(
            var1 == null ? null : var1.getName(),
            var1 == null ? null : var1.getValue(),
            var1 == null ? null : var1.getPath(),
            var1 == null ? null : var1.getDomain(),
            var1 == null ? 1 : var1.getVersion()
        );
    }

    public NewCookie(Cookie var1, String var2, int var3, boolean var4) {
        this(var1);
        this.comment = var2;
        this.maxAge = var3;
        this.secure = var4;
    }

    public static NewCookie valueOf(String var0) {
        return (NewCookie)delegate.fromString(var0);
    }

    public String getComment() {
        return this.comment;
    }

    public int getMaxAge() {
        return this.maxAge;
    }

    public boolean isSecure() {
        return this.secure;
    }

    public Cookie toCookie() {
        return new Cookie(this.getName(), this.getValue(), this.getPath(), this.getDomain(), this.getVersion());
    }

    @Override
    public String toString() {
        return delegate.toString(this);
    }

    @Override
    public int hashCode() {
        int var1 = super.hashCode();
        var1 = 59 * var1 + (this.comment != null ? this.comment.hashCode() : 0);
        var1 = 59 * var1 + this.maxAge;
        return 59 * var1 + (this.secure ? 1 : 0);
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == null) {
            return false;
        }

        if (this.getClass() != var1.getClass()) {
            return false;
        }

        NewCookie var2 = (NewCookie)var1;
        if (this.getName() == var2.getName() || this.getName() != null && this.getName().equals(var2.getName())) {
            if (this.getValue() == var2.getValue() || this.getValue() != null && this.getValue().equals(var2.getValue())) {
                if (this.getVersion() != var2.getVersion()) {
                    return false;
                }

                if (this.getPath() == var2.getPath() || this.getPath() != null && this.getPath().equals(var2.getPath())) {
                    if (this.getDomain() == var2.getDomain() || this.getDomain() != null && this.getDomain().equals(var2.getDomain())) {
                        if (this.comment == var2.comment || this.comment != null && this.comment.equals(var2.comment)) {
                            return this.maxAge != var2.maxAge ? false : this.secure == var2.secure;
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}

