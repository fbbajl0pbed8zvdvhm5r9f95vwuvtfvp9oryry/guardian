package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
class class_1611 extends class_1490 {
    public class_1611(class_1609 var1) {
        super(class_1609.method_5623(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.field_6355 = var1;
    }

    @Override
    protected int method_4983() {
        return class_1609.method_5624(this.field_6355).size() + 1;
    }

    @Override
    protected void method_4990(int var1, boolean var2) {
        if (var1 < class_1609.method_5624(this.field_6355).size()) {
            class_1609.method_5619(this.field_6355, var1);
            class_1609.method_5620(this.field_6355, null);
        }
    }

    @Override
    protected boolean method_4984(int var1) {
        if (class_1609.method_5624(this.field_6355).size() == 0) {
            return false;
        } else if (var1 >= class_1609.method_5624(this.field_6355).size()) {
            return false;
        } else {
            return class_1609.method_5625(this.field_6355) != null
                ? class_1609.method_5625(this.field_6355).field_6391.equals(((class_1625)class_1609.method_5624(this.field_6355).get(var1)).field_6391)
                : var1 == class_1609.method_5626(this.field_6355);
        }
    }

    @Override
    protected boolean method_4993(int var1) {
        return false;
    }

    @Override
    protected int method_4992() {
        return this.method_4983() * 36;
    }

    @Override
    protected void method_4996() {
        this.field_6355.renderBackground();
    }

    @Override
    protected void method_4988(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_1609.method_5624(this.field_6355).size()) {
            this.method_5633(var1, var2, var3, var4, var5);
        }
    }

    private void method_5633(int var1, int var2, int var3, int var4, Tessellator var5) {
        class_1625 var6 = (class_1625)class_1609.method_5624(this.field_6355).get(var1);
        this.field_6355.drawWithShadow(class_1609.method_5628(this.field_6355), var6.field_6391, var2 + 2, var3 + 1, 16777215);
        this.field_6355.drawWithShadow(class_1609.method_5630(this.field_6355), var6.field_6393, var2 + 2, var3 + 12, 7105644);
        this.field_6355
            .drawWithShadow(
                class_1609.method_5631(this.field_6355),
                var6.field_6392,
                var2 + 2 + 207 - class_1609.method_5632(this.field_6355).getStringWidth(var6.field_6392),
                var3 + 1,
                5000268
            );
    }
}

