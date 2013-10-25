package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.SnooperScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
class class_397 extends ListWidget {
    public class_397(SnooperScreen var1) {
        super(var1.field_22534, var1.field_22535, var1.field_22536, 80, var1.field_22536 - 40, var1.field_22540.fontHeight + 1);
        this.field_1293 = var1;
    }

    @Override
    protected int method_21905() {
        return SnooperScreen.method_1089(this.field_1293).size();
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
        this.field_1293.field_22540.draw((String)SnooperScreen.method_1089(this.field_1293).get(var1), 10, var3, 16777215);
        this.field_1293.field_22540.draw((String)SnooperScreen.method_1090(this.field_1293).get(var1), 230, var3, 16777215);
    }

    @Override
    protected int method_21912() {
        return this.field_22514 - 10;
    }
}

