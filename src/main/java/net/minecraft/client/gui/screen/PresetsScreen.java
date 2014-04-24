package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.FlatWorldGeneratorSettings;
import net.minecraft.world.gen.chunk.FlatWorldLayer;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class PresetsScreen extends Screen {
    private static ItemRenderer presetItemRenderer = new ItemRenderer(null);
    private static final List PRESETS = Lists.newArrayList();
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
        this.customPresetField = new TextFieldWidget(2, this.textRenderer, 50, 40, this.width - 100, 20);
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
    public void handleMouse() {
        super.handleMouse();
        this.listWidget.handleMouse();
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

    private static void addRedstonePreset(String var0, Item var1, Biome var2, FlatWorldLayer... var3) {
        addPreset(var0, var1, var2, null, var3);
    }

    private static void addPreset(String var0, Item var1, Biome var2, List var3, FlatWorldLayer... var4) {
        FlatWorldGeneratorSettings var5 = new FlatWorldGeneratorSettings();

        for (int var6 = var4.length - 1; var6 >= 0; var6--) {
            var5.getLayers().add(var4[var6]);
        }

        var5.setBiome(var2.id);
        var5.processLayers();
        if (var3 != null) {
            for (String var7 : var3) {
                var5.getFeatures().put(var7, Maps.newHashMap());
            }
        }

        PRESETS.add(new PresetsScreen__FlatWorldPreset(var1, var0, var5.toString()));
    }

    static {
        addPreset(
            "Classic Flat",
            Item.byBlock(Blocks.GRASS),
            Biome.PLAINS,
            Arrays.asList("village"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(2, Blocks.DIRT),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addPreset(
            "Tunnelers' Dream",
            Item.byBlock(Blocks.STONE),
            Biome.EXTREME_HILLS,
            Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(5, Blocks.DIRT),
            new FlatWorldLayer(230, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addPreset(
            "Water World",
            Item.byBlock(Blocks.FLOWING_WATER),
            Biome.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(90, Blocks.WATER),
            new FlatWorldLayer(5, Blocks.SAND),
            new FlatWorldLayer(5, Blocks.DIRT),
            new FlatWorldLayer(5, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addPreset(
            "Overworld",
            Item.byBlock(Blocks.TALLGRASS),
            Biome.PLAINS,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(59, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addPreset(
            "Snowy Kingdom",
            Item.byBlock(Blocks.SNOW_LAYER),
            Biome.ICE_PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Blocks.SNOW_LAYER),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(59, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addPreset(
            "Bottomless Pit",
            Items.FEATHER,
            Biome.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(2, Blocks.COBBLESTONE)
        );
        addPreset(
            "Desert",
            Item.byBlock(Blocks.SAND),
            Biome.DESERT,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"),
            new FlatWorldLayer(8, Blocks.SAND),
            new FlatWorldLayer(52, Blocks.SANDSTONE),
            new FlatWorldLayer(3, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addRedstonePreset(
            "Redstone Ready",
            Items.REDSTONE,
            Biome.DESERT,
            new FlatWorldLayer(52, Blocks.SANDSTONE),
            new FlatWorldLayer(3, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
    }
}

