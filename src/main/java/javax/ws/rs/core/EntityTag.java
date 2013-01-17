package javax.ws.rs.core;

import javax.ws.rs.ext.RuntimeDelegate;
import javax.ws.rs.ext.RuntimeDelegate$HeaderDelegate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EntityTag {
    private String value;
    private boolean weak;
    private static final RuntimeDelegate$HeaderDelegate delegate = RuntimeDelegate.getInstance().createHeaderDelegate(EntityTag.class);

    public EntityTag(String var1) {
        this(var1, false);
    }

    public EntityTag(String var1, boolean var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("value==null");
        }

        this.value = var1;
        this.weak = var2;
    }

    public static EntityTag valueOf(String var0) {
        return (EntityTag)delegate.fromString(var0);
    }

    public boolean isWeak() {
        return this.weak;
    }

    public String getValue() {
        return this.value;
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == null) {
            return false;
        }

        if (!(var1 instanceof EntityTag)) {
            return super.equals(var1);
        }

        EntityTag var2 = (EntityTag)var1;
        return this.value.equals(var2.getValue()) && this.weak == var2.isWeak();
    }

    @Override
    public int hashCode() {
        int var1 = 3;
        var1 = 17 * var1 + (this.value != null ? this.value.hashCode() : 0);
        return 17 * var1 + (this.weak ? 1 : 0);
    }

    @Override
    public String toString() {
        return delegate.toString(this);
    }
}

