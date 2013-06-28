package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.Validate;

/**
 * The namespace and path must contain only lowercase letters ([a-z]), digits ([0-9]), or the characters '_', '.', and '-'. The path can also contain the standard path separator '/'.
 */
@Environment(EnvType.CLIENT)
public class Identifier {
    private final String namespace;
    private final String path;

    public Identifier(String var1, String var2) {
        Validate.notNull(var2);
        if (var1 != null && var1.length() != 0) {
            this.namespace = var1;
        } else {
            this.namespace = "minecraft";
        }

        this.path = var2;
    }

    public Identifier(String var1) {
        String var2 = "minecraft";
        String var3 = var1;
        int var4 = var1.indexOf(58);
        if (var4 >= 0) {
            var3 = var1.substring(var4 + 1, var1.length());
            if (var4 > 1) {
                var2 = var1.substring(0, var4);
            }
        }

        this.namespace = var2.toLowerCase();
        this.path = var3;
    }

    public String getPath() {
        return this.path;
    }

    public String getNamespace() {
        return this.namespace;
    }

    @Override
    public String toString() {
        return this.namespace + ":" + this.path;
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

