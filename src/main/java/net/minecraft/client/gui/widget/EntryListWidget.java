package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1803;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
public abstract class EntryListWidget extends ListWidget {
    public EntryListWidget(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6) {
        super(var1, var2, var3, var4, var5, var6);
    }

    @Override
    protected void method_21901(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean method_21895(int var1) {
        return false;
    }

    @Override
    protected void method_21894() {
    }

    @Override
    protected void method_21899(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        this.method_6697(var1).method_6700(var1, var2, var3, this.method_21909(), var4, var5, var6, var7, this.method_21910(var6, var7) == var1);
    }

    public boolean mouseClicked(int var1, int var2, int var3) {
        if (this.method_21915(var2)) {
            int var4 = this.method_21910(var1, var2);
            if (var4 >= 0) {
                int var5 = this.xStart + this.field_22514 / 2 - this.method_21909() / 2 + 2;
                int var6 = this.yStart + 4 - this.method_21918() + var4 * this.field_22515 + this.field_22517;
                int var7 = var1 - var5;
                int var8 = var2 - var6;
                if (this.method_6697(var4).method_6699(var4, var1, var2, var3, var7, var8)) {
                    this.method_21908(false);
                    return true;
                }
            }
        }

        return false;
    }

    public boolean mouseReleased(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < this.method_21905(); var4++) {
            int var5 = this.xStart + this.field_22514 / 2 - this.method_21909() / 2 + 2;
            int var6 = this.yStart + 4 - this.method_21918() + var4 * this.field_22515 + this.field_22517;
            int var7 = var1 - var5;
            int var8 = var2 - var6;
            this.method_6697(var4).method_6701(var4, var1, var2, var3, var7, var8);
        }

        this.method_21908(true);
        return false;
    }

    public abstract class_1803 method_6697(int i);
}

