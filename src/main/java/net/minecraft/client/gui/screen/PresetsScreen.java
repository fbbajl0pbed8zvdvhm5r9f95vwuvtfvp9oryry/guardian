package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.chunk.FlatWorldGeneratorSettings;
import net.minecraft.world.gen.chunk.FlatWorldLayer;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class PresetsScreen extends Screen {
    private static final List<PresetsScreen.FlatWorldPreset> PRESETS = Lists.newArrayList();
    private final CustomizeFlatWorldScreen parent;
    private String titleText;
    private String shareText;
    private String listText;
    private PresetsScreen.PresetsListWidget listWidget;
    private ButtonWidget selectButton;
    private TextFieldWidget customPresetField;

    public PresetsScreen(CustomizeFlatWorldScreen customizeFlatWorldScreen) {
        this.parent = customizeFlatWorldScreen;
    }

    @Override
    public void init() {
        this.buttons.clear();
        Keyboard.enableRepeatEvents(true);
        this.titleText = I18n.translate("createWorld.customize.presets.title");
        this.shareText = I18n.translate("createWorld.customize.presets.share");
        this.listText = I18n.translate("createWorld.customize.presets.list");
        this.customPresetField = new TextFieldWidget(2, this.textRenderer, 50, 40, this.width - 100, 20);
        this.listWidget = new PresetsScreen.PresetsListWidget();
        this.customPresetField.setMaxLength(1230);
        this.customPresetField.setText(this.parent.getGeneratorOptions());
        this.selectButton = this.addButton(
            new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("createWorld.customize.presets.select"))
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
    protected void mouseClicked(int i, int j, int k) {
        this.customPresetField.mouseClicked(i, j, k);
        super.mouseClicked(i, j, k);
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (!this.customPresetField.keyPressed(c, i)) {
            super.keyPressed(c, i);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.id == 0 && this.isPresetSelected()) {
            this.parent.setGeneratorOptions(this.customPresetField.getText());
            this.minecraft.openScreen(this.parent);
        } else if (buttonWidget.id == 1) {
            this.minecraft.openScreen(this.parent);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.listWidget.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.titleText, this.width / 2, 8, 16777215);
        this.drawString(this.textRenderer, this.shareText, 50, 30, 10526880);
        this.drawString(this.textRenderer, this.listText, 50, 70, 10526880);
        this.customPresetField.render();
        super.render(i, j, f);
    }

    @Override
    public void tick() {
        this.customPresetField.tick();
        super.tick();
    }

    public void activateSelectButtonIfPresetSelected() {
        this.selectButton.active = this.isPresetSelected();
    }

    private boolean isPresetSelected() {
        return this.listWidget.selectedEntryIndex > -1 && this.listWidget.selectedEntryIndex < PRESETS.size() || this.customPresetField.getText().length() > 1;
    }

    private static void addFlatWorldPreset(String string, Item item, Biome biome, List<String> list, FlatWorldLayer... flatWorldLayers) {
        addFlatWorldPreset(string, item, 0, biome, list, flatWorldLayers);
    }

    private static void addFlatWorldPreset(String string, Item item, int i, Biome biome, List<String> list, FlatWorldLayer... flatWorldLayers) {
        FlatWorldGeneratorSettings flatWorldGeneratorSettings = new FlatWorldGeneratorSettings();

        for (int j = flatWorldLayers.length - 1; j >= 0; j--) {
            flatWorldGeneratorSettings.getLayers().add(flatWorldLayers[j]);
        }

        flatWorldGeneratorSettings.setBiome(Biome.getId(biome));
        flatWorldGeneratorSettings.processLayers();

        for (String string2 : list) {
            flatWorldGeneratorSettings.getFeatures().put(string2, Maps.newHashMap());
        }

        PRESETS.add(new PresetsScreen.FlatWorldPreset(item, i, string, flatWorldGeneratorSettings.toString()));
    }

    static {
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.classic_flat"),
            Item.byBlock(Blocks.GRASS),
            Biomes.PLAINS,
            Arrays.asList("village"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(2, Blocks.DIRT),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.tunnelers_dream"),
            Item.byBlock(Blocks.STONE),
            Biomes.EXTREME_HILLS,
            Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(5, Blocks.DIRT),
            new FlatWorldLayer(230, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.water_world"),
            Items.WATER_BUCKET,
            Biomes.DEEP_OCEAN,
            Arrays.asList("biome_1", "oceanmonument"),
            new FlatWorldLayer(90, Blocks.WATER),
            new FlatWorldLayer(5, Blocks.SAND),
            new FlatWorldLayer(5, Blocks.DIRT),
            new FlatWorldLayer(5, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.overworld"),
            Item.byBlock(Blocks.TALLGRASS),
            TallPlantBlock.Type.GRASS.getId(),
            Biomes.PLAINS,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(59, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.snowy_kingdom"),
            Item.byBlock(Blocks.SNOW_LAYER),
            Biomes.ICE_FLATS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Blocks.SNOW_LAYER),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(59, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.bottomless_pit"),
            Items.FEATHER,
            Biomes.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(2, Blocks.COBBLESTONE)
        );
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.desert"),
            Item.byBlock(Blocks.SAND),
            Biomes.DESERT,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"),
            new FlatWorldLayer(8, Blocks.SAND),
            new FlatWorldLayer(52, Blocks.SANDSTONE),
            new FlatWorldLayer(3, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.redstone_ready"),
            Items.REDSTONE,
            Biomes.DESERT,
            Collections.emptyList(),
            new FlatWorldLayer(52, Blocks.SANDSTONE),
            new FlatWorldLayer(3, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.the_void"),
            Item.byBlock(Blocks.BARRIER),
            Biomes.VOID,
            Arrays.asList("decoration"),
            new FlatWorldLayer(1, Blocks.AIR)
        );
    }

    @Environment(EnvType.CLIENT)
    static class FlatWorldPreset {
        public Item presetItem;
        public int presetItemMetadata;
        public String presetName;
        public String presetLayers;

        public FlatWorldPreset(Item item, int i, String string, String string2) {
            this.presetItem = item;
            this.presetItemMetadata = i;
            this.presetName = string;
            this.presetLayers = string2;
        }
    }

    @Environment(EnvType.CLIENT)
    class PresetsListWidget extends ListWidget {
        public int selectedEntryIndex = -1;

        public PresetsListWidget() {
            super(PresetsScreen.this.minecraft, PresetsScreen.this.width, PresetsScreen.this.height, 80, PresetsScreen.this.height - 37, 24);
        }

        private void renderEntry(int i, int j, Item item, int k) {
            this.render(i + 1, j + 1);
            GlStateManager.enableRescaleNormal();
            Lighting.turnOnGui();
            PresetsScreen.this.itemRenderer.renderGuiItemModel(new ItemStack(item, 1, item.hasCustomData() ? k : 0), i + 2, j + 2);
            Lighting.turnOff();
            GlStateManager.disableRescaleNormal();
        }

        private void render(int i, int j) {
            this.render(i, j, 0, 0);
        }

        private void render(int i, int j, int k, int l) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(GuiElement.STATS_ICONS_LOCATION);
            float f = 0.0078125F;
            float g = 0.0078125F;
            int m = 18;
            int n = 18;
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(i + 0, j + 18, PresetsScreen.this.drawOffset).texture((k + 0) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 18, j + 18, PresetsScreen.this.drawOffset).texture((k + 18) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 18, j + 0, PresetsScreen.this.drawOffset).texture((k + 18) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 0, j + 0, PresetsScreen.this.drawOffset).texture((k + 0) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
            tesselator.end();
        }

        @Override
        protected int size() {
            return PresetsScreen.PRESETS.size();
        }

        @Override
        protected void entryClicked(int i, boolean bl, int j, int k) {
            this.selectedEntryIndex = i;
            PresetsScreen.this.activateSelectButtonIfPresetSelected();
            PresetsScreen.this.customPresetField.setText(PresetsScreen.PRESETS.get(PresetsScreen.this.listWidget.selectedEntryIndex).presetLayers);
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return i == this.selectedEntryIndex;
        }

        @Override
        protected void renderBackground() {
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
            PresetsScreen.FlatWorldPreset flatWorldPreset = PresetsScreen.PRESETS.get(i);
            this.renderEntry(j, k, flatWorldPreset.presetItem, flatWorldPreset.presetItemMetadata);
            PresetsScreen.this.textRenderer.draw(flatWorldPreset.presetName, j + 18 + 5, k + 6, 16777215);
        }
    }
}

