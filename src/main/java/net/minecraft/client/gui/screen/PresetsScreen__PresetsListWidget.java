package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class PresetsScreen__PresetsListWidget extends ListWidget {
    public int selectedEntryIndex;

    public PresetsScreen__PresetsListWidget(PresetsScreen var1) {
        super(var1.minecraft, var1.width, var1.height, 80, var1.height - 37, 24);
        this.screen = var1;
        this.selectedEntryIndex = -1;
    }

    private void renderIcon(int var1, int var2, int var3) {
        this.render(var1 + 1, var2 + 1);
        GL11.glEnable(32826);
        Lighting.turnOnGui();
        PresetsScreen.getPresetsItemRenderer()
            .renderGuiItem(this.screen.textRenderer, this.screen.minecraft.getTextureManager(), new ItemStack(var3, 1, 0), var1 + 2, var2 + 2);
        Lighting.turnOff();
        GL11.glDisable(32826);
    }

    private void render(int var1, int var2) {
        this.render(var1, var2, 0, 0);
    }

    private void render(int var1, int var2, int var3, int var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.screen.minecraft.getTextureManager().bind(GuiElement.STATS_ICONS_LOCATION);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        Tesselator var9 = Tesselator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + 18, this.screen.drawOffset, (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 18, this.screen.drawOffset, (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.vertex(var1 + 18, var2 + 0, this.screen.drawOffset, (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.vertex(var1 + 0, var2 + 0, this.screen.drawOffset, (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.end();
    }

    @Override
    protected int size() {
        return PresetsScreen.getPresetsList().size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2) {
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
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        PresetsScreen__FlatWorldPreset var6 = (PresetsScreen__FlatWorldPreset)PresetsScreen.getPresetsList().get(var1);
        this.renderIcon(var2, var3, var6.icon);
        this.screen.textRenderer.draw(var6.presetName, var2 + 18 + 5, var3 + 6, 16777215);
    }
}

