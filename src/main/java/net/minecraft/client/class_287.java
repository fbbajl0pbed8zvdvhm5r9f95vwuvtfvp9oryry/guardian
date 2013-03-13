package net.minecraft.client;

import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class class_287 {
    class_287() {
    }

    public abstract class_305 method_702();

    public abstract String method_707();

    public abstract Map method_708();

    public abstract List method_705();

    public final Boolean method_4920(Object... var1) {
        return (Boolean)this.method_703(class_299.method_4924(var1), this, var1);
    }

    public final String method_704(Object... var1) {
        return (String)this.method_703(class_299.method_740(var1), this, var1);
    }

    public final String method_4921(Object... var1) {
        return (String)this.method_703(class_299.method_4923(var1), this, var1);
    }

    public final boolean method_4922(Object... var1) {
        return class_299.method_744(var1).method_734(this);
    }

    public final List method_706(Object... var1) {
        return (List)this.method_703(class_299.method_744(var1), this, var1);
    }

    private Object method_703(class_298 var1, class_287 var2, Object[] var3) {
        try {
            return var1.method_735(var2);
        } catch (class_293 var5) {
            throw class_295.method_721(var5, var3, class_297.method_728(var2));
        }
    }
}

