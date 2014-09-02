package net.minecraft.client;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.CustomizeFlatLevelScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.gen.layer.FlatWorldLayer;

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
        GlStateManager.enableRescaleNormal();
        if (var3 != null && var3.getItem() != null) {
            DiffuseLighting.enable();
            this.field_5071.itemRenderer.renderGuiItemModel(var3, var1 + 2, var2 + 2);
            DiffuseLighting.disable();
        }

        GlStateManager.disableRescaleNormal();
    }

    private void method_4239(int var1, int var2) {
        this.method_4238(var1, var2, 0, 0);
    }

    private void method_4238(int var1, int var2, int var3, int var4) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(DrawableHelper.STATS_ICON_TEXTURE);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tessellator var9 = Tessellator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        var10.method_21806();
        var10.method_9728(var1 + 0, var2 + 18, CustomizeFlatLevelScreen.method_6746(this.field_5071), (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.method_9728(var1 + 18, var2 + 18, CustomizeFlatLevelScreen.method_6743(this.field_5071), (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.method_9728(var1 + 18, var2 + 0, CustomizeFlatLevelScreen.method_6744(this.field_5071), (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var10.method_9728(var1 + 0, var2 + 0, CustomizeFlatLevelScreen.method_6745(this.field_5071), (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.method_9927();
    }

    @Override
    protected int getEntryCount() {
        return CustomizeFlatLevelScreen.method_4231(this.field_5071).getLayers().size();
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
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
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        FlatWorldLayer var7 = (FlatWorldLayer)CustomizeFlatLevelScreen.method_4231(this.field_5071)
            .getLayers()
            .get(CustomizeFlatLevelScreen.method_4231(this.field_5071).getLayers().size() - var1 - 1);
        BlockState var8 = var7.getBlockState();
        Block var9 = var8.getBlock();
        Item var10 = Item.fromBlock(var9);
        ItemStack var11 = var9 != Blocks.AIR && var10 != null ? new ItemStack(var10, 1, var9.getData(var8)) : null;
        String var12 = var11 == null ? "Air" : var10.getDisplayName(var11);
        if (var10 == null) {
            if (var9 == Blocks.WATER || var9 == Blocks.FLOWING_WATER) {
                var10 = Items.WATER_BUCKET;
            } else if (var9 == Blocks.LAVA || var9 == Blocks.FLOWING_LAVA) {
                var10 = Items.LAVA_BUCKET;
            }

            if (var10 != null) {
                var11 = new ItemStack(var10, 1, var9.getData(var8));
                var12 = var9.getTranslatedName();
            }
        }

        this.method_4237(var2, var3, var11);
        this.field_5071.textRenderer.draw(var12, var2 + 18 + 5, var3 + 3, 16777215);
        String var13;
        if (var1 == 0) {
            var13 = I18n.translate("createWorld.customize.flat.layer.top", var7.getThickness());
        } else if (var1 == CustomizeFlatLevelScreen.method_4231(this.field_5071).getLayers().size() - 1) {
            var13 = I18n.translate("createWorld.customize.flat.layer.bottom", var7.getThickness());
        } else {
            var13 = I18n.translate("createWorld.customize.flat.layer", var7.getThickness());
        }

        this.field_5071.textRenderer.draw(var13, var2 + 2 + 213 - this.field_5071.textRenderer.getStringWidth(var13), var3 + 3, 16777215);
    }

    @Override
    protected int getScrollbarPosition() {
        return this.width - 70;
    }
}

