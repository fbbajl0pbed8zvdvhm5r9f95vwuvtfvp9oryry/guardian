package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
class class_5011 extends class_5027 {
    public class_5011(class_5009 var1) {
        super(
            class_5009.method_22006(var1),
            class_5009.method_22008(var1),
            class_5009.method_21994(var1, 2),
            class_5009.method_22010(var1),
            class_5009.method_21994(var1, 9) - class_5009.method_21994(var1, 2),
            12
        );
        this.field_22597 = var1;
    }

    @Override
    protected int method_22097() {
        return class_5009.method_22002(this.field_22597).field_22856.size() + 1;
    }

    @Override
    protected void method_22102(int var1, boolean var2) {
        if (var1 < class_5009.method_22002(this.field_22597).field_22856.size()) {
            class_5009.method_21998(this.field_22597, var1);
        }
    }

    @Override
    protected boolean method_22098(int var1) {
        return var1 == class_5009.method_22013(this.field_22597);
    }

    @Override
    protected int method_22103() {
        return this.method_22097() * 12;
    }

    @Override
    protected void method_22104() {
    }

    @Override
    protected void method_22101(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_5009.method_22002(this.field_22597).field_22856.size()) {
            this.method_22032(var1, var2, var3, var4, var5);
        }
    }

    private void method_22032(int var1, int var2, int var3, int var4, Tessellator var5) {
        String var6 = (String)class_5009.method_22002(this.field_22597).field_22856.get(var1);
        this.field_22597.method_21884(class_5009.method_22025(this.field_22597), var6, var2 + 2, var3 + 1, 16777215);
    }
}

