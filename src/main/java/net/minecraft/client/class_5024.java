package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
class class_5024 extends class_5021 {
    public class_5024(class_5022 var1) {
        super(class_5022.method_22077(var1), var1.field_22535, var1.field_22536, 32, var1.field_22536 - 64, 36);
        this.field_22693 = var1;
    }

    @Override
    protected int method_22056() {
        return class_5022.method_22078(this.field_22693).size() + 1;
    }

    @Override
    protected void method_22063(int var1, boolean var2) {
        if (var1 < class_5022.method_22078(this.field_22693).size()) {
            class_5022.method_22074(this.field_22693, var1);
            class_5022.method_22075(this.field_22693, null);
        }
    }

    @Override
    protected boolean method_22057(int var1) {
        if (class_5022.method_22078(this.field_22693).size() == 0) {
            return false;
        }

        if (var1 >= class_5022.method_22078(this.field_22693).size()) {
            return false;
        }

        if (class_5022.method_22079(this.field_22693) != null) {
            boolean var2 = class_5022.method_22079(this.field_22693)
                .field_22899
                .equals(((class_5081)class_5022.method_22078(this.field_22693).get(var1)).field_22899);
            if (var2) {
                class_5022.method_22074(this.field_22693, var1);
            }

            return var2;
        } else {
            return var1 == class_5022.method_22080(this.field_22693);
        }
    }

    @Override
    protected boolean method_22413(int var1) {
        return false;
    }

    @Override
    protected int method_22065() {
        return this.method_22056() * 36;
    }

    @Override
    protected void method_22068() {
        this.field_22693.method_21946();
    }

    @Override
    protected void method_22061(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_5022.method_22078(this.field_22693).size()) {
            this.method_22089(var1, var2, var3, var4, var5);
        }
    }

    private void method_22089(int var1, int var2, int var3, int var4, Tessellator var5) {
        class_5081 var6 = (class_5081)class_5022.method_22078(this.field_22693).get(var1);
        this.field_22693.method_21884(class_5022.method_22081(this.field_22693), var6.field_22899, var2 + 2, var3 + 1, 16777215);
        this.field_22693.method_21884(class_5022.method_22083(this.field_22693), var6.field_22901, var2 + 2, var3 + 12, 7105644);
        this.field_22693
            .method_21884(
                class_5022.method_22085(this.field_22693),
                var6.field_22900,
                var2 + 2 + 207 - class_5022.method_22087(this.field_22693).getStringWidth(var6.field_22900),
                var3 + 1,
                5000268
            );
    }
}

