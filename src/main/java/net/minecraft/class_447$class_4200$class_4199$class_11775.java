package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.widget.ItemStackWidget;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class class_447$class_4200$class_4199$class_11775 extends ItemStackWidget {
    class_447$class_4200$class_4199$class_11775(final StatsScreen.ItemStatsListWidget.Entry param1, final ItemStack itemStack) {
        super(StatsScreen.ItemStatsListWidget.method_73421(var1.field_18751), 1, 1, 18, 18, itemStack.getName(), itemStack, false, true);
        this.field_62170 = var1;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, StatsScreen.SLOT_TEXTURE, this.field_62170.method_73380(), this.field_62170.method_73382(), 18, 18);
        super.renderWidget(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    protected void method_73392(DrawContext drawContext, int i, int j) {
        super.method_73392(drawContext, this.field_62170.method_73380() + 18, this.field_62170.method_73382() + 18);
    }
}

