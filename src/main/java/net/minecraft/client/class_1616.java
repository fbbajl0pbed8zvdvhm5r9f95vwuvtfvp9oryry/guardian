package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
class class_1616 extends class_1490 {
    public class_1616(class_1612 var1) {
        super(class_1612.method_5666(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.field_6365 = var1;
    }

    @Override
    protected int method_4983() {
        return class_1612.method_5657(this.field_6365).size() + 1;
    }

    @Override
    protected void method_4990(int var1, boolean var2) {
        if (var1 < class_1612.method_5657(this.field_6365).size()) {
            class_1612.method_5652(this.field_6365, var1);
        }
    }

    @Override
    protected boolean method_4984(int var1) {
        return var1 == class_1612.method_5656(this.field_6365);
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
        this.field_6365.renderBackground();
    }

    @Override
    protected void method_4988(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_1612.method_5657(this.field_6365).size()) {
            this.method_5669(var1, var2, var3, var4, var5);
        }
    }

    private void method_5669(int var1, int var2, int var3, int var4, Tessellator var5) {
        class_1623 var6 = (class_1623)class_1612.method_5657(this.field_6365).get(var1);
        this.field_6365.drawWithShadow(class_1612.method_5667(this.field_6365), var6.field_6386, var2 + 2, var3 + 1, 16777215);
        this.field_6365.drawWithShadow(class_1612.method_5668(this.field_6365), var6.field_6387, var2 + 2, var3 + 12, 7105644);
    }
}

