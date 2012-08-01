package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class class_274 implements class_275 {
    private final class_298 field_836;
    private final class_298 field_837;

    class_274(class_298 var1, class_298 var2) {
        this.field_836 = var1;
        this.field_837 = var2;
    }

    @Override
    public boolean method_685(Object var1) {
        return this.field_836.method_734(var1) && this.field_837.method_734(this.field_836.method_735(var1));
    }

    @Override
    public Object method_686(Object var1) {
        Object var2;
        try {
            var2 = this.field_836.method_735(var1);
        } catch (class_293 var6) {
            throw class_293.method_720(var6, this.field_836);
        }

        try {
            return this.field_837.method_735(var2);
        } catch (class_293 var5) {
            throw class_293.method_718(var5, this.field_836);
        }
    }

    @Override
    public String method_684() {
        return this.field_837.method_732();
    }

    @Override
    public String toString() {
        return this.field_836.toString() + ", with " + this.field_837.toString();
    }
}

