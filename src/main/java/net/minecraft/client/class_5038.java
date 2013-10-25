package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
class class_5038 extends class_5021 {
    public class_5038(class_5034 var1) {
        super(class_5034.method_22196(var1), var1.field_22535, var1.field_22536, 32, var1.field_22536 - 64, 36);
        this.field_22762 = var1;
    }

    @Override
    protected int method_22056() {
        return class_5034.method_22192(this.field_22762).size() + 1;
    }

    @Override
    protected void method_22063(int var1, boolean var2) {
        if (var1 < class_5034.method_22192(this.field_22762).size()) {
            class_5034.method_22188(this.field_22762, var1);
        }
    }

    @Override
    protected boolean method_22057(int var1) {
        return var1 == class_5034.method_22191(this.field_22762);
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
        this.field_22762.method_21946();
    }

    @Override
    protected void method_22061(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_5034.method_22192(this.field_22762).size()) {
            this.method_22203(var1, var2, var3, var4, var5);
        }
    }

    private void method_22203(int var1, int var2, int var3, int var4, Tessellator var5) {
        class_5074 var6 = (class_5074)class_5034.method_22192(this.field_22762).get(var1);
        this.field_22762.method_21884(class_5034.method_22198(this.field_22762), var6.field_22880, var2 + 2, var3 + 1, 16777215);
        this.field_22762.method_21884(class_5034.method_22200(this.field_22762), var6.field_22881, var2 + 2, var3 + 12, 7105644);
    }
}

