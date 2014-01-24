package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.gen.chunk.FlatWorldLayer;
import org.lwjgl.opengl.GL11;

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
        GL11.glEnable(32826);
        if (var3 != null && var3.getItem() != null) {
            Lighting.turnOnGui();
            CustomizeFlatWorldScreen.getItemRenderer()
                .renderGuiItem(this.parent.textRenderer, this.parent.minecraft.getTextureManager(), var3, var1 + 2, var2 + 2);
            Lighting.turnOff();
        }

        GL11.glDisable(32826);
    }

    private void renderIcon(int var1, int var2) {
        this.renderIcon(var1, var2, 0, 0);
    }

    private void renderIcon(int var1, int var2, int var3, int var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.parent.minecraft.getTextureManager().bind(GuiElement.STATS_ICONS_LOCATION);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tesselator var9 = Tesselator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + 18, CustomizeFlatWorldScreen.getZOffset1(this.parent), (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 18, CustomizeFlatWorldScreen.getZOffset2(this.parent), (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 0, CustomizeFlatWorldScreen.getZOffset3(this.parent), (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.vertex(var1 + 0, var2 + 0, CustomizeFlatWorldScreen.getZOffset4(this.parent), (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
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
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        FlatWorldLayer var8 = (FlatWorldLayer)CustomizeFlatWorldScreen.getHelper(this.parent)
            .getLayers()
            .get(CustomizeFlatWorldScreen.getHelper(this.parent).getLayers().size() - var1 - 1);
        Item var9 = Item.byBlock(var8.getBlock());
        ItemStack var10 = var8.getBlock() != Blocks.AIR && var9 != null ? new ItemStack(var9, 1, var8.getBlockMetadata()) : null;
        String var11 = var10 == null ? "Air" : var9.getName(var10);
        this.renderIcon(var2, var3, var10);
        this.parent.textRenderer.draw(var11, var2 + 18 + 5, var3 + 3, 16777215);
        String var12;
        if (var1 == 0) {
            var12 = I18n.translate("createWorld.customize.flat.layer.top", var8.getSize());
        } else if (var1 == CustomizeFlatWorldScreen.getHelper(this.parent).getLayers().size() - 1) {
            var12 = I18n.translate("createWorld.customize.flat.layer.bottom", var8.getSize());
        } else {
            var12 = I18n.translate("createWorld.customize.flat.layer", var8.getSize());
        }

        this.parent.textRenderer.draw(var12, var2 + 2 + 213 - this.parent.textRenderer.getWidth(var12), var3 + 3, 16777215);
    }

    @Override
    protected int getScrollbarPosition() {
        return this.width - 70;
    }
}

