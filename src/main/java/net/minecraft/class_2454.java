package net.minecraft;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_2454 {
    private final String field_10946;
    private final List field_10947;

    public class_2454(String var1, List var2) {
        this.field_10946 = var1;
        this.field_10947 = var2;
    }

    public List method_10045() {
        return this.field_10947;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof class_2454)) {
            return false;
        }

        class_2454 var2 = (class_2454)var1;
        return !this.field_10946.equals(var2.field_10946) ? false : this.field_10947.equals(var2.field_10947);
    }

    @Override
    public int hashCode() {
        int var1 = this.field_10946.hashCode();
        return 31 * var1 + this.field_10947.hashCode();
    }
}

