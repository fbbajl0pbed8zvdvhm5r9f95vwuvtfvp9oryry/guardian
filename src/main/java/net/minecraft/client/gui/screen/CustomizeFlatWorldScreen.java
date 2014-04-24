package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.world.gen.chunk.FlatWorldGeneratorSettings;

@Environment(EnvType.CLIENT)
public class CustomizeFlatWorldScreen extends Screen {
    private static ItemRenderer itemRenderer = new ItemRenderer(null);
    private final CreateWorldScreen parent;
    private FlatWorldGeneratorSettings generator = FlatWorldGeneratorSettings.ofDefault();
    private String title;
    private String blockText;
    private String heightText;
    private CustomizeFlatWorldScreen__LayerListWidget layers;
    private ButtonWidget addLayer;
    private ButtonWidget editLayer;
    private ButtonWidget removeLayer;

    public CustomizeFlatWorldScreen(CreateWorldScreen var1, String var2) {
        this.parent = var1;
        this.setGeneratorOptions(var2);
    }

    public String getGeneratorOptions() {
        return this.generator.toString();
    }

    public void setGeneratorOptions(String var1) {
        this.generator = FlatWorldGeneratorSettings.of(var1);
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.title = I18n.translate("createWorld.customize.flat.title");
        this.blockText = I18n.translate("createWorld.customize.flat.tile");
        this.heightText = I18n.translate("createWorld.customize.flat.height");
        this.layers = new CustomizeFlatWorldScreen__LayerListWidget(this);
        this.buttons
            .add(
                this.addLayer = new ButtonWidget(
                    2, this.width / 2 - 154, this.height - 52, 100, 20, I18n.translate("createWorld.customize.flat.addLayer") + " (NYI)"
                )
            );
        this.buttons
            .add(
                this.editLayer = new ButtonWidget(
                    3, this.width / 2 - 50, this.height - 52, 100, 20, I18n.translate("createWorld.customize.flat.editLayer") + " (NYI)"
                )
            );
        this.buttons
            .add(
                this.removeLayer = new ButtonWidget(
                    4, this.width / 2 - 155, this.height - 52, 150, 20, I18n.translate("createWorld.customize.flat.removeLayer")
                )
            );
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("gui.done")));
        this.buttons.add(new ButtonWidget(5, this.width / 2 + 5, this.height - 52, 150, 20, I18n.translate("createWorld.customize.presets")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")));
        this.addLayer.visible = this.editLayer.visible = false;
        this.generator.processLayers();
        this.setActive();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.layers.handleMouse();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        int var2 = this.generator.getLayers().size() - this.layers.focusedEntry - 1;
        if (var1.id == 1) {
            this.minecraft.openScreen(this.parent);
        } else if (var1.id == 0) {
            this.parent.generatorOptions = this.getGeneratorOptions();
            this.minecraft.openScreen(this.parent);
        } else if (var1.id == 5) {
            this.minecraft.openScreen(new PresetsScreen(this));
        } else if (var1.id == 4 && this.isActive()) {
            this.generator.getLayers().remove(var2);
            this.layers.focusedEntry = Math.min(this.layers.focusedEntry, this.generator.getLayers().size() - 1);
        }

        this.generator.processLayers();
        this.setActive();
    }

    public void setActive() {
        boolean var1 = this.isActive();
        this.removeLayer.active = var1;
        this.editLayer.active = var1;
        this.editLayer.active = false;
        this.addLayer.active = false;
    }

    private boolean isActive() {
        return this.layers.focusedEntry > -1 && this.layers.focusedEntry < this.generator.getLayers().size();
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.layers.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        int var4 = this.width / 2 - 92 - 16;
        this.drawString(this.textRenderer, this.blockText, var4, 32, 16777215);
        this.drawString(this.textRenderer, this.heightText, var4 + 2 + 213 - this.textRenderer.getWidth(this.heightText), 32, 16777215);
        super.render(var1, var2, var3);
    }
}

