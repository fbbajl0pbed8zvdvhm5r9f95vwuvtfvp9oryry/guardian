package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.gen.chunk.FlatWorldLayer;

@Environment(EnvType.CLIENT)
class CustomizeFlatWorldScreen__LayerListWidget extends ListWidget {
    public int focusedEntry;

    public CustomizeFlatWorldScreen__LayerListWidget(CustomizeFlatWorldScreen var1) {
        super(var1.minecraft, var1.width, var1.height, 43, var1.height - 60, 24);
        this.parent = var1;
        this.focusedEntry = -1;
    }

    private void renderIcon(int var1, int var2, ItemStack var3) {
        this.renderIcon(var1 + 1, var2 + 1);
        GlStateManager.enableRescaleNormal();
        if (var3 != null && var3.getItem() != null) {
            Lighting.turnOnGui();
            this.parent.itemRenderer.renderGuiItemModel(var3, var1 + 2, var2 + 2);
            Lighting.turnOff();
        }

        GlStateManager.disableRescaleNormal();
    }

    private void renderIcon(int var1, int var2) {
        this.renderIcon(var1, var2, 0, 0);
    }

    private void renderIcon(int var1, int var2, int var3, int var4) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(GuiElement.STATS_ICONS_LOCATION);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tesselator var9 = Tesselator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        var10.begin();
        var10.vertex(var1 + 0, var2 + 18, CustomizeFlatWorldScreen.getZOffset1(this.parent), (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.vertex(var1 + 18, var2 + 18, CustomizeFlatWorldScreen.getZOffset2(this.parent), (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.vertex(var1 + 18, var2 + 0, CustomizeFlatWorldScreen.getZOffset3(this.parent), (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var10.vertex(var1 + 0, var2 + 0, CustomizeFlatWorldScreen.getZOffset4(this.parent), (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.end();
    }

    @Override
    protected int size() {
        return CustomizeFlatWorldScreen.getHelper(this.parent).getLayers().size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        this.focusedEntry = var1;
        this.parent.setActive();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == this.focusedEntry;
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        FlatWorldLayer var7 = (FlatWorldLayer)CustomizeFlatWorldScreen.getHelper(this.parent)
            .getLayers()
            .get(CustomizeFlatWorldScreen.getHelper(this.parent).getLayers().size() - var1 - 1);
        BlockState var8 = var7.getBlockState();
        Block var9 = var8.getBlock();
        Item var10 = Item.byBlock(var9);
        ItemStack var11 = var9 != Blocks.AIR && var10 != null ? new ItemStack(var10, 1, var9.getMetadataFromState(var8)) : null;
        String var12 = var11 == null ? "Air" : var10.getName(var11);
        if (var10 == null) {
            if (var9 == Blocks.WATER || var9 == Blocks.FLOWING_WATER) {
                var10 = Items.WATER_BUCKET;
            } else if (var9 == Blocks.LAVA || var9 == Blocks.FLOWING_LAVA) {
                var10 = Items.LAVA_BUCKET;
            }

            if (var10 != null) {
                var11 = new ItemStack(var10, 1, var9.getMetadataFromState(var8));
                var12 = var9.getName();
            }
        }

        this.renderIcon(var2, var3, var11);
        this.parent.textRenderer.draw(var12, var2 + 18 + 5, var3 + 3, 16777215);
        String var13;
        if (var1 == 0) {
            var13 = I18n.translate("createWorld.customize.flat.layer.top", var7.getSize());
        } else if (var1 == CustomizeFlatWorldScreen.getHelper(this.parent).getLayers().size() - 1) {
            var13 = I18n.translate("createWorld.customize.flat.layer.bottom", var7.getSize());
        } else {
            var13 = I18n.translate("createWorld.customize.flat.layer", var7.getSize());
        }

        this.parent.textRenderer.draw(var13, var2 + 2 + 213 - this.parent.textRenderer.getWidth(var13), var3 + 3, 16777215);
    }

    @Override
    protected int getScrollbarPosition() {
        return this.width - 70;
    }
}

