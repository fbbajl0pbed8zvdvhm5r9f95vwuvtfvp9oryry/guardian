package net.minecraft.client.gui.screen.world;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions__Builder;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class CustomizeWorldPresetsScreen extends Screen {
    private static final List PRESETS = Lists.newArrayList();
    private CustomizeWorldPresetsScreen__PresetsWidget presets;
    private ButtonWidget usePresetButton;
    private TextFieldWidget presetField;
    private CustomizeWorldScreen parent;
    protected String title = "Customize World Presets";
    private String sharePresetText;
    private String presetListText;

    public CustomizeWorldPresetsScreen(CustomizeWorldScreen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.buttons.clear();
        Keyboard.enableRepeatEvents(true);
        this.title = I18n.translate("createWorld.customize.custom.presets.title");
        this.sharePresetText = I18n.translate("createWorld.customize.presets.share");
        this.presetListText = I18n.translate("createWorld.customize.presets.list");
        this.presetField = new TextFieldWidget(2, this.textRenderer, 50, 40, this.width - 100, 20);
        this.presets = new CustomizeWorldPresetsScreen__PresetsWidget(this);
        this.presetField.setMaxLength(2000);
        this.presetField.setText(this.parent.getOverworldGeneratorOptions());
        this.buttons
            .add(
                this.usePresetButton = new ButtonWidget(
                    0, this.width / 2 - 102, this.height - 27, 100, 20, I18n.translate("createWorld.customize.presets.select")
                )
            );
        this.buttons.add(new ButtonWidget(1, this.width / 2 + 3, this.height - 27, 100, 20, I18n.translate("gui.cancel")));
        this.updateButtons();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.presets.handleMouse();
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        this.presetField.mouseClicked(var1, var2, var3);
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (!this.presetField.keyPressed(var1, var2)) {
            super.keyPressed(var1, var2);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        switch (var1.id) {
            case 0:
                this.parent.selectOverworldGeneratorOptions(this.presetField.getText());
                this.minecraft.openScreen(this.parent);
                break;
            case 1:
                this.minecraft.openScreen(this.parent);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.presets.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        this.drawString(this.textRenderer, this.sharePresetText, 50, 30, 10526880);
        this.drawString(this.textRenderer, this.presetListText, 50, 70, 10526880);
        this.presetField.render();
        super.render(var1, var2, var3);
    }

    @Override
    public void tick() {
        this.presetField.tick();
        super.tick();
    }

    public void updateButtons() {
        this.usePresetButton.active = this.hasSelectedPreset();
    }

    private boolean hasSelectedPreset() {
        return this.presets.selected > -1 && this.presets.selected < PRESETS.size() || this.presetField.getText().length() > 1;
    }

    static {
        OverworldGeneratorOptions__Builder var0 = OverworldGeneratorOptions__Builder.fromJson(
            "{ \"coordinateScale\":684.412, \"heightScale\":684.412, \"upperLimitScale\":512.0, \"lowerLimitScale\":512.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":5000.0, \"mainNoiseScaleY\":1000.0, \"mainNoiseScaleZ\":5000.0, \"baseSize\":8.5, \"stretchY\":8.0, \"biomeDepthWeight\":2.0, \"biomeDepthOffset\":0.5, \"biomeScaleWeight\":2.0, \"biomeScaleOffset\":0.375, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":255 }"
        );
        Identifier var1 = new Identifier("textures/gui/presets/water.png");
        PRESETS.add(new CustomizeWorldPresetsScreen__CustomWorldPreset(I18n.translate("createWorld.customize.custom.preset.waterWorld"), var1, var0));
        var0 = OverworldGeneratorOptions__Builder.fromJson(
            "{\"coordinateScale\":3000.0, \"heightScale\":6000.0, \"upperLimitScale\":250.0, \"lowerLimitScale\":512.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":80.0, \"mainNoiseScaleY\":160.0, \"mainNoiseScaleZ\":80.0, \"baseSize\":8.5, \"stretchY\":10.0, \"biomeDepthWeight\":1.0, \"biomeDepthOffset\":0.0, \"biomeScaleWeight\":1.0, \"biomeScaleOffset\":0.0, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":63 }"
        );
        var1 = new Identifier("textures/gui/presets/isles.png");
        PRESETS.add(new CustomizeWorldPresetsScreen__CustomWorldPreset(I18n.translate("createWorld.customize.custom.preset.isleLand"), var1, var0));
        var0 = OverworldGeneratorOptions__Builder.fromJson(
            "{\"coordinateScale\":684.412, \"heightScale\":684.412, \"upperLimitScale\":512.0, \"lowerLimitScale\":512.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":5000.0, \"mainNoiseScaleY\":1000.0, \"mainNoiseScaleZ\":5000.0, \"baseSize\":8.5, \"stretchY\":5.0, \"biomeDepthWeight\":2.0, \"biomeDepthOffset\":1.0, \"biomeScaleWeight\":4.0, \"biomeScaleOffset\":1.0, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":63 }"
        );
        var1 = new Identifier("textures/gui/presets/delight.png");
        PRESETS.add(new CustomizeWorldPresetsScreen__CustomWorldPreset(I18n.translate("createWorld.customize.custom.preset.caveDelight"), var1, var0));
        var0 = OverworldGeneratorOptions__Builder.fromJson(
            "{\"coordinateScale\":738.41864, \"heightScale\":157.69133, \"upperLimitScale\":801.4267, \"lowerLimitScale\":1254.1643, \"depthNoiseScaleX\":374.93652, \"depthNoiseScaleZ\":288.65228, \"depthNoiseScaleExponent\":1.2092624, \"mainNoiseScaleX\":1355.9908, \"mainNoiseScaleY\":745.5343, \"mainNoiseScaleZ\":1183.464, \"baseSize\":1.8758626, \"stretchY\":1.7137525, \"biomeDepthWeight\":1.7553768, \"biomeDepthOffset\":3.4701107, \"biomeScaleWeight\":1.0, \"biomeScaleOffset\":2.535211, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":63 }"
        );
        var1 = new Identifier("textures/gui/presets/madness.png");
        PRESETS.add(new CustomizeWorldPresetsScreen__CustomWorldPreset(I18n.translate("createWorld.customize.custom.preset.mountains"), var1, var0));
        var0 = OverworldGeneratorOptions__Builder.fromJson(
            "{\"coordinateScale\":684.412, \"heightScale\":684.412, \"upperLimitScale\":512.0, \"lowerLimitScale\":512.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":1000.0, \"mainNoiseScaleY\":3000.0, \"mainNoiseScaleZ\":1000.0, \"baseSize\":8.5, \"stretchY\":10.0, \"biomeDepthWeight\":1.0, \"biomeDepthOffset\":0.0, \"biomeScaleWeight\":1.0, \"biomeScaleOffset\":0.0, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":20 }"
        );
        var1 = new Identifier("textures/gui/presets/drought.png");
        PRESETS.add(new CustomizeWorldPresetsScreen__CustomWorldPreset(I18n.translate("createWorld.customize.custom.preset.drought"), var1, var0));
        var0 = OverworldGeneratorOptions__Builder.fromJson(
            "{\"coordinateScale\":684.412, \"heightScale\":684.412, \"upperLimitScale\":2.0, \"lowerLimitScale\":64.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":80.0, \"mainNoiseScaleY\":160.0, \"mainNoiseScaleZ\":80.0, \"baseSize\":8.5, \"stretchY\":12.0, \"biomeDepthWeight\":1.0, \"biomeDepthOffset\":0.0, \"biomeScaleWeight\":1.0, \"biomeScaleOffset\":0.0, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":6 }"
        );
        var1 = new Identifier("textures/gui/presets/chaos.png");
        PRESETS.add(new CustomizeWorldPresetsScreen__CustomWorldPreset(I18n.translate("createWorld.customize.custom.preset.caveChaos"), var1, var0));
        var0 = OverworldGeneratorOptions__Builder.fromJson(
            "{\"coordinateScale\":684.412, \"heightScale\":684.412, \"upperLimitScale\":512.0, \"lowerLimitScale\":512.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":80.0, \"mainNoiseScaleY\":160.0, \"mainNoiseScaleZ\":80.0, \"baseSize\":8.5, \"stretchY\":12.0, \"biomeDepthWeight\":1.0, \"biomeDepthOffset\":0.0, \"biomeScaleWeight\":1.0, \"biomeScaleOffset\":0.0, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":true, \"seaLevel\":40 }"
        );
        var1 = new Identifier("textures/gui/presets/luck.png");
        PRESETS.add(new CustomizeWorldPresetsScreen__CustomWorldPreset(I18n.translate("createWorld.customize.custom.preset.goodLuck"), var1, var0));
    }
}

