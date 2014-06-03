package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.SnooperScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
class class_397 extends ListWidget {
    public class_397(SnooperScreen var1) {
        super(var1.minecraft, var1.width, var1.height, 80, var1.height - 40, var1.font.fontHeight + 1);
        this.field_1293 = var1;
    }

    @Override
    protected int getItemCount() {
        return SnooperScreen.method_1089(this.field_1293).size();
    }

    @Override
    protected void selectItem(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean isSelectedItem(int var1) {
        return false;
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderItem(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        this.field_1293.font.draw((String)SnooperScreen.method_1089(this.field_1293).get(var1), 10, var3, 16777215);
        this.field_1293.font.draw((String)SnooperScreen.method_1090(this.field_1293).get(var1), 230, var3, 16777215);
    }

    @Override
    protected int getScrollbarPosition() {
        return this.width - 10;
    }
}

