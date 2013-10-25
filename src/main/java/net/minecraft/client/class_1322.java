package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.SuperflatPresetScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_1322 extends ListWidget {
    public int field_5088;

    public class_1322(SuperflatPresetScreen var1) {
        super(var1.field_22534, var1.field_22535, var1.field_22536, 80, var1.field_22536 - 37, 24);
        this.field_5089 = var1;
        this.field_5088 = -1;
    }

    private void method_4256(int var1, int var2, Item var3) {
        this.method_4258(var1 + 1, var2 + 1);
        GL11.glEnable(32826);
        DiffuseLighting.enable();
        SuperflatPresetScreen.method_4253()
            .method_5762(this.field_5089.field_22540, this.field_5089.field_22534.getTextureManager(), new ItemStack(var3, 1, 0), var1 + 2, var2 + 2);
        DiffuseLighting.disable();
        GL11.glDisable(32826);
    }

    private void method_4258(int var1, int var2) {
        this.method_4257(var1, var2, 0, 0);
    }

    private void method_4257(int var1, int var2, int var3, int var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_5089.field_22534.getTextureManager().bindTexture(DrawableHelper.field_22504);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tessellator var9 = Tessellator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + 18, SuperflatPresetScreen.method_6748(this.field_5089), (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 18, SuperflatPresetScreen.method_6749(this.field_5089), (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 0, SuperflatPresetScreen.method_6750(this.field_5089), (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.vertex(var1 + 0, var2 + 0, SuperflatPresetScreen.method_6751(this.field_5089), (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.end();
    }

    @Override
    protected int method_21905() {
        return SuperflatPresetScreen.method_4254().size();
    }

    @Override
    protected void method_21901(int var1, boolean var2, int var3, int var4) {
        this.field_5088 = var1;
        this.field_5089.updateSelectButton();
        SuperflatPresetScreen.method_4251(this.field_5089)
            .setText(((class_1321)SuperflatPresetScreen.method_4254().get(SuperflatPresetScreen.method_4248(this.field_5089).field_5088)).field_5087);
    }

    @Override
    protected boolean method_21895(int var1) {
        return var1 == this.field_5088;
    }

    @Override
    protected void method_21894() {
    }

    @Override
    protected void method_21899(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        class_1321 var8 = (class_1321)SuperflatPresetScreen.method_4254().get(var1);
        this.method_4256(var2, var3, var8.field_7765);
        this.field_5089.field_22540.draw(var8.field_5086, var2 + 18 + 5, var3 + 6, 16777215);
    }
}

