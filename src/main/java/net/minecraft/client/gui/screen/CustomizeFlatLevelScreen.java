package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1319;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.util.CommonI18n;
import net.minecraft.world.gen.FlatWorldHelper;

@Environment(EnvType.CLIENT)
public class CustomizeFlatLevelScreen extends Screen {
    private static ItemRenderer field_5060 = new ItemRenderer();
    private final CreateWorldScreen parent;
    private FlatWorldHelper helper = FlatWorldHelper.createDefault();
    private String title;
    private String tileText;
    private String heightText;
    private class_1319 field_5066;
    private ButtonWidget addLayer;
    private ButtonWidget editLayer;
    private ButtonWidget removeLayer;

    public CustomizeFlatLevelScreen(CreateWorldScreen var1, String var2) {
        this.parent = var1;
        this.setConfigHelper(var2);
    }

    public String getConfigString() {
        return this.helper.toString();
    }

    public void setConfigHelper(String var1) {
        this.helper = FlatWorldHelper.getHelper(var1);
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.title = CommonI18n.translate("createWorld.customize.flat.title");
        this.tileText = CommonI18n.translate("createWorld.customize.flat.tile");
        this.heightText = CommonI18n.translate("createWorld.customize.flat.height");
        this.field_5066 = new class_1319(this);
        this.buttons
            .add(
                this.addLayer = new ButtonWidget(
                    2, this.width / 2 - 154, this.height - 52, 100, 20, CommonI18n.translate("createWorld.customize.flat.addLayer") + " (NYI)"
                )
            );
        this.buttons
            .add(
                this.editLayer = new ButtonWidget(
                    3, this.width / 2 - 50, this.height - 52, 100, 20, CommonI18n.translate("createWorld.customize.flat.editLayer") + " (NYI)"
                )
            );
        this.buttons
            .add(
                this.removeLayer = new ButtonWidget(
                    4, this.width / 2 - 155, this.height - 52, 150, 20, CommonI18n.translate("createWorld.customize.flat.removeLayer")
                )
            );
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, CommonI18n.translate("gui.done")));
        this.buttons.add(new ButtonWidget(5, this.width / 2 + 5, this.height - 52, 150, 20, CommonI18n.translate("createWorld.customize.presets")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, CommonI18n.translate("gui.cancel")));
        this.addLayer.visible = this.editLayer.visible = false;
        this.helper.updateLayerLevel();
        this.updateButtons();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        int var2 = this.helper.getLayers().size() - this.field_5066.field_5070 - 1;
        if (var1.id == 1) {
            this.mc.openScreen(this.parent);
        } else if (var1.id == 0) {
            this.parent.generatorOptions = this.getConfigString();
            this.mc.openScreen(this.parent);
        } else if (var1.id == 5) {
            this.mc.openScreen(new SuperflatPresetScreen(this));
        } else if (var1.id == 4 && this.hasLayerSelected()) {
            this.helper.getLayers().remove(var2);
            this.field_5066.field_5070 = Math.min(this.field_5066.field_5070, this.helper.getLayers().size() - 1);
        }

        this.helper.updateLayerLevel();
        this.updateButtons();
    }

    public void updateButtons() {
        boolean var1 = this.hasLayerSelected();
        this.removeLayer.active = var1;
        this.editLayer.active = var1;
        this.editLayer.active = false;
        this.addLayer.active = false;
    }

    private boolean hasLayerSelected() {
        return this.field_5066.field_5070 > -1 && this.field_5066.field_5070 < this.helper.getLayers().size();
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.field_5066.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        int var4 = this.width / 2 - 92 - 16;
        this.drawWithShadow(this.textRenderer, this.tileText, var4, 32, 16777215);
        this.drawWithShadow(this.textRenderer, this.heightText, var4 + 2 + 213 - this.textRenderer.getStringWidth(this.heightText), 32, 16777215);
        super.render(var1, var2, var3);
    }
}

