package net.minecraft.client.gui.screen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.item.Item;
import net.minecraft.locale.I18n;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.FlatWorldGeneratorSettings;
import net.minecraft.world.gen.chunk.FlatWorldLayer;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class PresetsScreen extends Screen {
    private static ItemRenderer presetItemRenderer = new ItemRenderer();
    private static final List<PresetsScreen__FlatWorldPreset> PRESETS = new ArrayList<>();
    private final CustomizeFlatWorldScreen parent;
    private String titleText;
    private String shareText;
    private String listText;
    private PresetsScreen__PresetsListWidget listWidget;
    private ButtonWidget selectButton;
    private TextFieldWidget customPresetField;

    public PresetsScreen(CustomizeFlatWorldScreen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.buttons.clear();
        Keyboard.enableRepeatEvents(true);
        this.titleText = I18n.translate("createWorld.customize.presets.title");
        this.shareText = I18n.translate("createWorld.customize.presets.share");
        this.listText = I18n.translate("createWorld.customize.presets.list");
        this.customPresetField = new TextFieldWidget(this.textRenderer, 50, 40, this.width - 100, 20);
        this.listWidget = new PresetsScreen__PresetsListWidget(this);
        this.customPresetField.setMaxLength(1230);
        this.customPresetField.setText(this.parent.getGeneratorOptions());
        this.buttons
            .add(
                this.selectButton = new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("createWorld.customize.presets.select"))
            );
        this.buttons.add(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")));
        this.activateSelectButtonIfPresetSelected();
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        this.customPresetField.mouseClicked(var1, var2, var3);
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (!this.customPresetField.keyPressed(var1, var2)) {
            super.keyPressed(var1, var2);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0 && this.isPresetSelected()) {
            this.parent.setGeneratorOptions(this.customPresetField.getText());
            this.minecraft.openScreen(this.parent);
        } else if (var1.id == 1) {
            this.minecraft.openScreen(this.parent);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.listWidget.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.titleText, this.width / 2, 8, 16777215);
        this.drawString(this.textRenderer, this.shareText, 50, 30, 10526880);
        this.drawString(this.textRenderer, this.listText, 50, 70, 10526880);
        this.customPresetField.render();
        super.render(var1, var2, var3);
    }

    @Override
    public void tick() {
        this.customPresetField.tick();
        super.tick();
    }

    public void activateSelectButtonIfPresetSelected() {
        boolean var1 = this.isPresetSelected();
        this.selectButton.active = var1;
    }

    private boolean isPresetSelected() {
        return this.listWidget.selectedEntryIndex > -1 && this.listWidget.selectedEntryIndex < PRESETS.size() || this.customPresetField.getText().length() > 1;
    }

    private static void addRedstonePreset(String var0, int var1, Biome var2, FlatWorldLayer... var3) {
        addPreset(var0, var1, var2, null, var3);
    }

    private static void addPreset(String var0, int var1, Biome var2, List<String> var3, FlatWorldLayer... var4) {
        FlatWorldGeneratorSettings var5 = new FlatWorldGeneratorSettings();

        for (int var6 = var4.length - 1; var6 >= 0; var6--) {
            var5.getLayers().add(var4[var6]);
        }

        var5.setBiome(var2.id);
        var5.processLayers();
        if (var3 != null) {
            for (String var7 : var3) {
                var5.getFeatures().put(var7, new HashMap<>());
            }
        }

        PRESETS.add(new PresetsScreen__FlatWorldPreset(var1, var0, var5.toString()));
    }

    static {
        addPreset(
            "Classic Flat",
            Block.GRASS.id,
            Biome.PLAINS,
            Arrays.asList("village"),
            new FlatWorldLayer(1, Block.GRASS.id),
            new FlatWorldLayer(2, Block.DIRT.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        addPreset(
            "Tunnelers' Dream",
            Block.STONE.id,
            Biome.EXTREME_HILLS,
            Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"),
            new FlatWorldLayer(1, Block.GRASS.id),
            new FlatWorldLayer(5, Block.DIRT.id),
            new FlatWorldLayer(230, Block.STONE.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        addPreset(
            "Water World",
            Block.FLOWING_WATER.id,
            Biome.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(90, Block.WATER.id),
            new FlatWorldLayer(5, Block.SAND.id),
            new FlatWorldLayer(5, Block.DIRT.id),
            new FlatWorldLayer(5, Block.STONE.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        addPreset(
            "Overworld",
            Block.TALLGRASS.id,
            Biome.PLAINS,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"),
            new FlatWorldLayer(1, Block.GRASS.id),
            new FlatWorldLayer(3, Block.DIRT.id),
            new FlatWorldLayer(59, Block.STONE.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        addPreset(
            "Snowy Kingdom",
            Block.SNOW_LAYER.id,
            Biome.ICE_PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Block.SNOW_LAYER.id),
            new FlatWorldLayer(1, Block.GRASS.id),
            new FlatWorldLayer(3, Block.DIRT.id),
            new FlatWorldLayer(59, Block.STONE.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        addPreset(
            "Bottomless Pit",
            Item.FEATHER.id,
            Biome.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Block.GRASS.id),
            new FlatWorldLayer(3, Block.DIRT.id),
            new FlatWorldLayer(2, Block.COBBLESTONE.id)
        );
        addPreset(
            "Desert",
            Block.SAND.id,
            Biome.DESERT,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"),
            new FlatWorldLayer(8, Block.SAND.id),
            new FlatWorldLayer(52, Block.SANDSTONE.id),
            new FlatWorldLayer(3, Block.STONE.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        addRedstonePreset(
            "Redstone Ready",
            Item.REDSTONE.id,
            Biome.DESERT,
            new FlatWorldLayer(52, Block.SANDSTONE.id),
            new FlatWorldLayer(3, Block.STONE.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
    }
}

