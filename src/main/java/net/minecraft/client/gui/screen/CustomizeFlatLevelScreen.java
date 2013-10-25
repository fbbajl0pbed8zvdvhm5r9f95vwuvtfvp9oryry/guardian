package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1319;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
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
    public void method_21947() {
        this.field_22537.clear();
        this.title = I18n.translate("createWorld.customize.flat.title");
        this.tileText = I18n.translate("createWorld.customize.flat.tile");
        this.heightText = I18n.translate("createWorld.customize.flat.height");
        this.field_5066 = new class_1319(this);
        this.field_22537
            .add(
                this.addLayer = new ButtonWidget(
                    2, this.field_22535 / 2 - 154, this.field_22536 - 52, 100, 20, I18n.translate("createWorld.customize.flat.addLayer") + " (NYI)"
                )
            );
        this.field_22537
            .add(
                this.editLayer = new ButtonWidget(
                    3, this.field_22535 / 2 - 50, this.field_22536 - 52, 100, 20, I18n.translate("createWorld.customize.flat.editLayer") + " (NYI)"
                )
            );
        this.field_22537
            .add(
                this.removeLayer = new ButtonWidget(
                    4, this.field_22535 / 2 - 155, this.field_22536 - 52, 150, 20, I18n.translate("createWorld.customize.flat.removeLayer")
                )
            );
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 155, this.field_22536 - 28, 150, 20, I18n.translate("gui.done")));
        this.field_22537.add(new ButtonWidget(5, this.field_22535 / 2 + 5, this.field_22536 - 52, 150, 20, I18n.translate("createWorld.customize.presets")));
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 + 5, this.field_22536 - 28, 150, 20, I18n.translate("gui.cancel")));
        this.addLayer.field_22512 = this.editLayer.field_22512 = false;
        this.helper.updateLayerLevel();
        this.updateButtons();
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        int var2 = this.helper.getLayers().size() - this.field_5066.field_5070 - 1;
        if (var1.id == 1) {
            this.field_22534.setScreen(this.parent);
        } else if (var1.id == 0) {
            this.parent.generatorOptions = this.getConfigString();
            this.field_22534.setScreen(this.parent);
        } else if (var1.id == 5) {
            this.field_22534.setScreen(new SuperflatPresetScreen(this));
        } else if (var1.id == 4 && this.hasLayerSelected()) {
            this.helper.getLayers().remove(var2);
            this.field_5066.field_5070 = Math.min(this.field_5066.field_5070, this.helper.getLayers().size() - 1);
        }

        this.helper.updateLayerLevel();
        this.updateButtons();
    }

    public void updateButtons() {
        boolean var1 = this.hasLayerSelected();
        this.removeLayer.field_22511 = var1;
        this.editLayer.field_22511 = var1;
        this.editLayer.field_22511 = false;
        this.addLayer.field_22511 = false;
    }

    private boolean hasLayerSelected() {
        return this.field_5066.field_5070 > -1 && this.field_5066.field_5070 < this.helper.getLayers().size();
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.field_5066.method_21897(var1, var2, var3);
        this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 8, 16777215);
        int var4 = this.field_22535 / 2 - 92 - 16;
        this.method_21884(this.field_22540, this.tileText, var4, 32, 16777215);
        this.method_21884(this.field_22540, this.heightText, var4 + 2 + 213 - this.field_22540.getStringWidth(this.heightText), 32, 16777215);
        super.method_21925(var1, var2, var3);
    }
}

