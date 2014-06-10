package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.SnooperScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
class class_397 extends ListWidget {
    public class_397(SnooperScreen var1) {
        super(var1.client, var1.width, var1.height, 80, var1.height - 40, var1.textRenderer.fontHeight + 1);
        this.field_1293 = var1;
    }

    @Override
    protected int getEntryCount() {
        return SnooperScreen.method_1089(this.field_1293).size();
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return false;
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        this.field_1293.textRenderer.draw((String)SnooperScreen.method_1089(this.field_1293).get(var1), 10, var3, 16777215);
        this.field_1293.textRenderer.draw((String)SnooperScreen.method_1090(this.field_1293).get(var1), 230, var3, 16777215);
    }

    @Override
    protected int getScrollbarPosition() {
        return this.width - 10;
    }
}

