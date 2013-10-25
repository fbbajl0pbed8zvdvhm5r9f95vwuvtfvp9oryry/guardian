package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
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
        super(var1.field_22534, var1.field_22535, var1.field_22536, 43, var1.field_22536 - 60, 24);
        this.field_5071 = var1;
        this.field_5070 = -1;
    }

    private void method_4237(int var1, int var2, ItemStack var3) {
        this.method_4239(var1 + 1, var2 + 1);
        GL11.glEnable(32826);
        if (var3 != null) {
            DiffuseLighting.enable();
            CustomizeFlatLevelScreen.method_4234()
                .method_5762(this.field_5071.field_22540, this.field_5071.field_22534.getTextureManager(), var3, var1 + 2, var2 + 2);
            DiffuseLighting.disable();
        }

        GL11.glDisable(32826);
    }

    private void method_4239(int var1, int var2) {
        this.method_4238(var1, var2, 0, 0);
    }

    private void method_4238(int var1, int var2, int var3, int var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_5071.field_22534.getTextureManager().bindTexture(DrawableHelper.field_22504);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tessellator var9 = Tessellator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + 18, CustomizeFlatLevelScreen.method_6743(this.field_5071), (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 18, CustomizeFlatLevelScreen.method_6744(this.field_5071), (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 0, CustomizeFlatLevelScreen.method_6745(this.field_5071), (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.vertex(var1 + 0, var2 + 0, CustomizeFlatLevelScreen.method_6746(this.field_5071), (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.end();
    }

    @Override
    protected int method_21905() {
        return CustomizeFlatLevelScreen.method_4231(this.field_5071).getLayers().size();
    }

    @Override
    protected void method_21901(int var1, boolean var2, int var3, int var4) {
        this.field_5070 = var1;
        this.field_5071.updateButtons();
    }

    @Override
    protected boolean method_21895(int var1) {
        return var1 == this.field_5070;
    }

    @Override
    protected void method_21894() {
    }

    @Override
    protected void method_21899(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        FlatWorldLayer var8 = (FlatWorldLayer)CustomizeFlatLevelScreen.method_4231(this.field_5071)
            .getLayers()
            .get(CustomizeFlatLevelScreen.method_4231(this.field_5071).getLayers().size() - var1 - 1);
        Item var9 = Item.fromBlock(var8.getBlock());
        ItemStack var10 = var8.getBlock() == Blocks.AIR ? null : new ItemStack(var9, 1, var8.getBlockData());
        String var11 = var10 != null && var9 != null ? var9.getDisplayName(var10) : "Air";
        this.method_4237(var2, var3, var10);
        this.field_5071.field_22540.draw(var11, var2 + 18 + 5, var3 + 3, 16777215);
        String var12;
        if (var1 == 0) {
            var12 = I18n.translate("createWorld.customize.flat.layer.top", var8.getThickness());
        } else if (var1 == CustomizeFlatLevelScreen.method_4231(this.field_5071).getLayers().size() - 1) {
            var12 = I18n.translate("createWorld.customize.flat.layer.bottom", var8.getThickness());
        } else {
            var12 = I18n.translate("createWorld.customize.flat.layer", var8.getThickness());
        }

        this.field_5071.field_22540.draw(var12, var2 + 2 + 213 - this.field_5071.field_22540.getStringWidth(var12), var3 + 3, 16777215);
    }

    @Override
    protected int method_21912() {
        return this.field_22514 - 70;
    }
}

