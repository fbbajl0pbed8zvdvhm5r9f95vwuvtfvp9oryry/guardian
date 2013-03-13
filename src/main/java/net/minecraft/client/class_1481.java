package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
class class_1481 extends class_1495 {
    public class_1481(class_1480 var1) {
        super(
            class_1480.method_4949(var1),
            class_1480.method_4951(var1),
            class_1480.method_4950(var1, 2),
            class_1480.method_4953(var1),
            class_1480.method_4950(var1, 9) - class_1480.method_4950(var1, 2),
            12
        );
        this.field_5750 = var1;
    }

    @Override
    protected int method_5012() {
        return class_1480.method_4955(this.field_5750).field_5909.size() + 1;
    }

    @Override
    protected void method_5016(int var1, boolean var2) {
        if (var1 < class_1480.method_4955(this.field_5750).field_5909.size()) {
            class_1480.method_4952(this.field_5750, var1);
        }
    }

    @Override
    protected boolean method_5013(int var1) {
        return var1 == class_1480.method_4956(this.field_5750);
    }

    @Override
    protected int method_5017() {
        return this.method_5012() * 12;
    }

    @Override
    protected void method_5018() {
    }

    @Override
    protected void method_5015(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_1480.method_4955(this.field_5750).field_5909.size()) {
            this.method_4962(var1, var2, var3, var4, var5);
        }
    }

    private void method_4962(int var1, int var2, int var3, int var4, Tessellator var5) {
        String var6 = (String)class_1480.method_4955(this.field_5750).field_5909.get(var1);
        this.field_5750.drawWithShadow(class_1480.method_4957(this.field_5750), var6, var2 + 2, var3 + 1, 16777215);
    }
}

