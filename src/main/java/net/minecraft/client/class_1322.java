package net.minecraft.client;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.SuperflatPresetScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class class_1322 extends ListWidget {
    public int field_5088;

    public class_1322(SuperflatPresetScreen var1) {
        super(var1.client, var1.width, var1.height, 80, var1.height - 37, 24);
        this.field_5089 = var1;
        this.field_5088 = -1;
    }

    private void method_9576(int var1, int var2, Item var3, int var4) {
        this.method_4258(var1 + 1, var2 + 1);
        GlStateManager.enableRescaleNormal();
        DiffuseLighting.enable();
        this.field_5089.itemRenderer.renderGuiItemModel(new ItemStack(var3, 1, var4), var1 + 2, var2 + 2);
        DiffuseLighting.disable();
        GlStateManager.disableRescaleNormal();
    }

    private void method_4258(int var1, int var2) {
        this.method_4257(var1, var2, 0, 0);
    }

    private void method_4257(int var1, int var2, int var3, int var4) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(DrawableHelper.STATS_ICON_TEXTURE);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tessellator var9 = Tessellator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        var10.method_21806();
        var10.method_9728(var1 + 0, var2 + 18, SuperflatPresetScreen.method_6751(this.field_5089), (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.method_9728(var1 + 18, var2 + 18, SuperflatPresetScreen.method_6748(this.field_5089), (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.method_9728(var1 + 18, var2 + 0, SuperflatPresetScreen.method_6749(this.field_5089), (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var10.method_9728(var1 + 0, var2 + 0, SuperflatPresetScreen.method_6750(this.field_5089), (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.method_9927();
    }

    @Override
    protected int getEntryCount() {
        return SuperflatPresetScreen.method_4254().size();
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
        this.field_5088 = var1;
        this.field_5089.updateSelectButton();
        SuperflatPresetScreen.method_4251(this.field_5089)
            .setText(((class_1321)SuperflatPresetScreen.method_4254().get(SuperflatPresetScreen.method_4248(this.field_5089).field_5088)).field_5087);
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == this.field_5088;
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        class_1321 var7 = (class_1321)SuperflatPresetScreen.method_4254().get(var1);
        this.method_9576(var2, var3, var7.field_7765, var7.field_10459);
        this.field_5089.textRenderer.draw(var7.field_5086, var2 + 18 + 5, var3 + 6, 16777215);
    }
}

