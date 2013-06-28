package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.CustomizeFlatLevelScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.gen.layer.FlatWorldLayer;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_1319 extends ListWidget {
    public int field_5070;

    public class_1319(CustomizeFlatLevelScreen var1) {
        super(var1.client, var1.width, var1.height, 43, var1.height - 60, 24);
        this.field_5071 = var1;
        this.field_5070 = -1;
    }

    private void method_4237(int var1, int var2, ItemStack var3) {
        this.method_4239(var1 + 1, var2 + 1);
        GL11.glEnable(32826);
        if (var3 != null) {
            DiffuseLighting.enable();
            CustomizeFlatLevelScreen.method_4234()
                .method_5762(this.field_5071.textRenderer, this.field_5071.client.getTextureManager(), var3, var1 + 2, var2 + 2);
            DiffuseLighting.disable();
        }

        GL11.glDisable(32826);
    }

    private void method_4239(int var1, int var2) {
        this.method_4238(var1, var2, 0, 0);
    }

    private void method_4238(int var1, int var2, int var3, int var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_5071.client.getTextureManager().bindTexture(DrawableHelper.STATS_ICON_TEXTURE);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tessellator var9 = Tessellator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + 18, this.field_5071.zOffset, (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 18, this.field_5071.zOffset, (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 0, this.field_5071.zOffset, (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.vertex(var1 + 0, var2 + 0, this.field_5071.zOffset, (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.end();
    }

    @Override
    protected int getEntryCount() {
        return CustomizeFlatLevelScreen.method_4231(this.field_5071).getLayers().size();
    }

    @Override
    protected void method_1057(int var1, boolean var2) {
        this.field_5070 = var1;
        this.field_5071.updateButtons();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == this.field_5070;
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5) {
        FlatWorldLayer var6 = (FlatWorldLayer)CustomizeFlatLevelScreen.method_4231(this.field_5071)
            .getLayers()
            .get(CustomizeFlatLevelScreen.method_4231(this.field_5071).getLayers().size() - var1 - 1);
        ItemStack var7 = var6.method_4109() == 0 ? null : new ItemStack(var6.method_4109(), 1, var6.getBlockData());
        String var8 = var7 == null ? "Air" : Item.ITEMS[var6.method_4109()].getName(var7);
        this.method_4237(var2, var3, var7);
        this.field_5071.textRenderer.draw(var8, var2 + 18 + 5, var3 + 3, 16777215);
        String var9;
        if (var1 == 0) {
            var9 = I18n.translate("createWorld.customize.flat.layer.top", var6.getThickness());
        } else if (var1 == CustomizeFlatLevelScreen.method_4231(this.field_5071).getLayers().size() - 1) {
            var9 = I18n.translate("createWorld.customize.flat.layer.bottom", var6.getThickness());
        } else {
            var9 = I18n.translate("createWorld.customize.flat.layer", var6.getThickness());
        }

        this.field_5071.textRenderer.draw(var9, var2 + 2 + 213 - this.field_5071.textRenderer.getStringWidth(var9), var3 + 3, 16777215);
    }

    @Override
    protected int getScrollbarPosition() {
        return this.field_5071.width - 70;
    }
}

