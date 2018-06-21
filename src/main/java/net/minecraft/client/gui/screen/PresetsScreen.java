package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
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
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.FlatWorldLayer;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;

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
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.titleText = I18n.translate("createWorld.customize.presets.title");
        this.shareText = I18n.translate("createWorld.customize.presets.share");
        this.listText = I18n.translate("createWorld.customize.presets.list");
        this.customPresetField = new TextFieldWidget(2, this.textRenderer, 50, 40, this.width - 100, 20);
        this.listWidget = new PresetsScreen.PresetsListWidget();
        this.children.add(this.listWidget);
        this.customPresetField.setMaxLength(1230);
        this.customPresetField.setText(this.parent.getGeneratorOptions().getAsJsonObject().get("flat_world_options").getAsString());
        this.children.add(this.customPresetField);
        this.selectButton = this.addButton(
            new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("createWorld.customize.presets.select")) {
                @Override
                public void click(double d, double e) {
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("flat_world_options", PresetsScreen.this.customPresetField.getText());
                    PresetsScreen.this.parent.setGeneratorOptions(jsonObject);
                    PresetsScreen.this.minecraft.openScreen(PresetsScreen.this.parent);
                }
            }
        );
        this.addButton(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                PresetsScreen.this.minecraft.openScreen(PresetsScreen.this.parent);
            }
        });
        this.activateSelectButtonIfPresetSelected();
    }

    @Override
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.customPresetField.getText();
        this.init(minecraft, i, j);
        this.customPresetField.setText(string);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.listWidget.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.titleText, this.width / 2, 8, 16777215);
        this.drawString(this.textRenderer, this.shareText, 50, 30, 10526880);
        this.drawString(this.textRenderer, this.listText, 50, 70, 10526880);
        this.customPresetField.render(i, j, f);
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

    private static void m_14317498(String string, ItemLike itemLike, Biome biome, List<String> list, FlatWorldLayer... flatWorldLayers) {
        addFlatWorldPreset(string, itemLike, 0, biome, list, flatWorldLayers);
    }

    private static void addFlatWorldPreset(String string, ItemLike itemLike, int i, Biome biome, List<String> list, FlatWorldLayer... flatWorldLayers) {
        FlatChunkGeneratorSettings flatChunkGeneratorSettings = ChunkGeneratorType.FLAT.createSettings();

        for (int j = flatWorldLayers.length - 1; j >= 0; j--) {
            flatChunkGeneratorSettings.getLayers().add(flatWorldLayers[j]);
        }

        flatChunkGeneratorSettings.setBiome(Biome.getId(biome));
        flatChunkGeneratorSettings.processLayers();

        for (String string2 : list) {
            flatChunkGeneratorSettings.getFeatures().put(string2, Maps.newHashMap());
        }

        PRESETS.add(new PresetsScreen.FlatWorldPreset(itemLike.asItem(), string, flatChunkGeneratorSettings.toString()));
    }

    static {
        m_14317498(
            I18n.translate("createWorld.customize.preset.classic_flat"),
            Blocks.GRASS_BLOCK,
            Biomes.PLAINS,
            Arrays.asList("village"),
            new FlatWorldLayer(1, Blocks.GRASS_BLOCK),
            new FlatWorldLayer(2, Blocks.DIRT),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        m_14317498(
            I18n.translate("createWorld.customize.preset.tunnelers_dream"),
            Blocks.STONE,
            Biomes.EXTREME_HILLS,
            Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"),
            new FlatWorldLayer(1, Blocks.GRASS_BLOCK),
            new FlatWorldLayer(5, Blocks.DIRT),
            new FlatWorldLayer(230, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        m_14317498(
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
        m_14317498(
            I18n.translate("createWorld.customize.preset.overworld"),
            Blocks.GRASS,
            Biomes.PLAINS,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"),
            new FlatWorldLayer(1, Blocks.GRASS_BLOCK),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(59, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        m_14317498(
            I18n.translate("createWorld.customize.preset.snowy_kingdom"),
            Blocks.SNOW_LAYER,
            Biomes.ICE_FLATS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Blocks.SNOW_LAYER),
            new FlatWorldLayer(1, Blocks.GRASS_BLOCK),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(59, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        m_14317498(
            I18n.translate("createWorld.customize.preset.bottomless_pit"),
            Items.FEATHER,
            Biomes.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Blocks.GRASS_BLOCK),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(2, Blocks.COBBLESTONE)
        );
        m_14317498(
            I18n.translate("createWorld.customize.preset.desert"),
            Blocks.SAND,
            Biomes.DESERT,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"),
            new FlatWorldLayer(8, Blocks.SAND),
            new FlatWorldLayer(52, Blocks.SANDSTONE),
            new FlatWorldLayer(3, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        m_14317498(
            I18n.translate("createWorld.customize.preset.redstone_ready"),
            Items.REDSTONE,
            Biomes.DESERT,
            Collections.emptyList(),
            new FlatWorldLayer(52, Blocks.SANDSTONE),
            new FlatWorldLayer(3, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        m_14317498(
            I18n.translate("createWorld.customize.preset.the_void"),
            Blocks.BARRIER,
            Biomes.VOID,
            Arrays.asList("decoration"),
            new FlatWorldLayer(1, Blocks.AIR)
        );
    }

    @Environment(EnvType.CLIENT)
    static class FlatWorldPreset {
        public Item presetItem;
        public String presetName;
        public String presetLayers;

        public FlatWorldPreset(Item item, String string, String string2) {
            this.presetItem = item;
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

        private void renderEntry(int i, int j, Item item) {
            this.render(i + 1, j + 1);
            GlStateManager.enableRescaleNormal();
            Lighting.turnOnGui();
            PresetsScreen.this.itemRenderer.renderGuiItemModel(new ItemStack(item), i + 2, j + 2);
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
            bufferBuilder.vertex(i + 0, j + 18, this.drawOffset).texture((k + 0) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 18, j + 18, this.drawOffset).texture((k + 18) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 18, j + 0, this.drawOffset).texture((k + 18) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 0, j + 0, this.drawOffset).texture((k + 0) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
            tesselator.end();
        }

        @Override
        protected int size() {
            return PresetsScreen.PRESETS.size();
        }

        @Override
        protected boolean entryClicked(int i, int j, double d, double e) {
            this.selectedEntryIndex = i;
            PresetsScreen.this.activateSelectButtonIfPresetSelected();
            PresetsScreen.this.customPresetField.setText(PresetsScreen.PRESETS.get(PresetsScreen.this.listWidget.selectedEntryIndex).presetLayers);
            PresetsScreen.this.customPresetField.setCursorToStart();
            return true;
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
            this.renderEntry(j, k, flatWorldPreset.presetItem);
            PresetsScreen.this.textRenderer.draw(flatWorldPreset.presetName, j + 18 + 5, k + 6, 16777215);
        }
    }
}

