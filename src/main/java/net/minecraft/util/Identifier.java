package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 * The namespace and path must contain only lowercase letters ([a-z]), digits ([0-9]), or the characters '_', '.', and '-'. The path can also contain the standard path separator '/'.
 */
public class Identifier {
    protected final String namespace;
    protected final String path;

    protected Identifier(int var1, String... var2) {
        this.namespace = StringUtils.isEmpty(var2[0]) ? "minecraft" : var2[0].toLowerCase();
        this.path = var2[1];
        Validate.notNull(this.path);
    }

    public Identifier(String var1) {
        this(0, method_10737(var1));
    }

    @Environment(EnvType.CLIENT)
    public Identifier(String var1, String var2) {
        this(0, var1, var2);
    }

    protected static String[] method_10737(String var0) {
        String[] var1 = new String[]{null, var0};
        int var2 = var0.indexOf(58);
        if (var2 >= 0) {
            var1[1] = var0.substring(var2 + 1, var0.length());
            if (var2 > 1) {
                var1[0] = var0.substring(0, var2);
            }
        }

        return var1;
    }

    public String getPath() {
        return this.path;
    }

    @Environment(EnvType.CLIENT)
    public String getNamespace() {
        return this.namespace;
    }

    @Override
    public String toString() {
        return this.namespace + ':' + this.path;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof Identifier)) {
            return false;
        }

        Identifier var2 = (Identifier)var1;
        return this.namespace.equals(var2.namespace) && this.path.equals(var2.path);
    }

    @Override
    public int hashCode() {
        return 31 * this.namespace.hashCode() + this.path.hashCode();
    }
}

