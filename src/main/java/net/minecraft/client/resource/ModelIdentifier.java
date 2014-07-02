package net.minecraft.client.resource;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class ModelIdentifier extends Identifier {
    private final String variant;

    protected ModelIdentifier(int var1, String... var2) {
        super(0, var2[0], var2[1]);
        this.variant = StringUtils.isEmpty(var2[2]) ? "normal" : var2[2].toLowerCase();
    }

    public ModelIdentifier(String var1) {
        this(0, splitModelIdentifier(var1));
    }

    public ModelIdentifier(Identifier var1, String var2) {
        this(var1.toString(), var2);
    }

    public ModelIdentifier(String var1, String var2) {
        this(0, splitModelIdentifier(var1 + '#' + (var2 == null ? "normal" : var2)));
    }

    protected static String[] splitModelIdentifier(String var0) {
        String[] var1 = new String[]{null, var0, null};
        int var2 = var0.indexOf(35);
        String var3 = var0;
        if (var2 >= 0) {
            var1[2] = var0.substring(var2 + 1, var0.length());
            if (var2 > 1) {
                var3 = var0.substring(0, var2);
            }
        }

        System.arraycopy(Identifier.splitIdentifier(var3), 0, var1, 0, 2);
        return var1;
    }

    public String getVariant() {
        return this.variant;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 instanceof ModelIdentifier && super.equals(var1)) {
            ModelIdentifier var2 = (ModelIdentifier)var1;
            return this.variant.equals(var2.variant);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + this.variant.hashCode();
    }

    @Override
    public String toString() {
        return super.toString() + '#' + this.variant;
    }
}

