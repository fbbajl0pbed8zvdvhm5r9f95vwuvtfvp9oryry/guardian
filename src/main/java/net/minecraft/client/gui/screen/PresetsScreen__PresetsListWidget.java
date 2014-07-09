package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class PresetsScreen__PresetsListWidget extends ListWidget {
    public int selectedEntryIndex;

    public PresetsScreen__PresetsListWidget(PresetsScreen var1) {
        super(var1.minecraft, var1.width, var1.height, 80, var1.height - 37, 24);
        this.screen = var1;
        this.selectedEntryIndex = -1;
    }

    private void renderEntry(int var1, int var2, Item var3, int var4) {
        this.render(var1 + 1, var2 + 1);
        GlStateManager.enableRescaleNormal();
        Lighting.turnOnGui();
        this.screen.itemRenderer.renderGuiItemModel(new ItemStack(var3, 1, var4), var1 + 2, var2 + 2);
        Lighting.turnOff();
        GlStateManager.disableRescaleNormal();
    }

    private void render(int var1, int var2) {
        this.render(var1, var2, 0, 0);
    }

    private void render(int var1, int var2, int var3, int var4) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(GuiElement.STATS_ICONS_LOCATION);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tesselator var9 = Tesselator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        var10.begin();
        var10.vertex(var1 + 0, var2 + 18, PresetsScreen.getZOffset1(this.screen), (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.vertex(var1 + 18, var2 + 18, PresetsScreen.getZOffset2(this.screen), (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var10.vertex(var1 + 18, var2 + 0, PresetsScreen.getZOffset3(this.screen), (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var10.vertex(var1 + 0, var2 + 0, PresetsScreen.getZOffset4(this.screen), (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.end();
    }

    @Override
    protected int size() {
        return PresetsScreen.getPresetsList().size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        this.selectedEntryIndex = var1;
        this.screen.activateSelectButtonIfPresetSelected();
        PresetsScreen.getField(this.screen)
            .setText(
                ((PresetsScreen__FlatWorldPreset)PresetsScreen.getPresetsList().get(PresetsScreen.getListWidget(this.screen).selectedEntryIndex)).presetLayers
            );
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == this.selectedEntryIndex;
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        PresetsScreen__FlatWorldPreset var7 = (PresetsScreen__FlatWorldPreset)PresetsScreen.getPresetsList().get(var1);
        this.renderEntry(var2, var3, var7.presetItem, var7.presetItemMetadata);
        this.screen.textRenderer.draw(var7.presetName, var2 + 18 + 5, var3 + 6, 16777215);
    }
}

