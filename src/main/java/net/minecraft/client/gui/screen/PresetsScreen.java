package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.util.math.MathHelper;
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
    private PresetsScreen.C_42029325 listWidget;
    private C_01559903 selectButton;
    private TextFieldWidget customPresetField;
    public int f_50870228 = -1;

    public PresetsScreen(CustomizeFlatWorldScreen customizeFlatWorldScreen) {
        this.parent = customizeFlatWorldScreen;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.customPresetField = new TextFieldWidget(this.textRenderer, 50, 40, this.width - 100, 20);
        this.customPresetField.setMaxLength(1230);
        this.customPresetField.setText(this.parent.getGeneratorOptions());
        this.children.add(this.customPresetField);
        this.titleText = I18n.translate("createWorld.customize.presets.title");
        this.shareText = I18n.translate("createWorld.customize.presets.share");
        this.listText = I18n.translate("createWorld.customize.presets.list");
        this.listWidget = new PresetsScreen.C_42029325();
        this.children.add(this.listWidget);
        this.selectButton = this.addButton(
            new C_01559903(this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("createWorld.customize.presets.select")) {
                @Override
                public void m_83430595() {
                    PresetsScreen.this.parent.setGeneratorOptions(PresetsScreen.this.customPresetField.getText());
                    PresetsScreen.this.minecraft.openScreen(PresetsScreen.this.parent);
                }
            }
        );
        this.addButton(new C_01559903(this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void m_83430595() {
                PresetsScreen.this.minecraft.openScreen(PresetsScreen.this.parent);
            }
        });
        this.activateSelectButtonIfPresetSelected();
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        return this.listWidget.mouseScrolled(d, e, f);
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
        return this.f_50870228 > -1 && this.f_50870228 < PRESETS.size() || this.customPresetField.getText().length() > 1;
    }

    private static void addFlatWorldPreset(String string, ItemLike itemLike, Biome biome, List<String> list, FlatWorldLayer... flatWorldLayers) {
        FlatChunkGeneratorSettings flatChunkGeneratorSettings = ChunkGeneratorType.FLAT.createSettings();

        for (int i = flatWorldLayers.length - 1; i >= 0; i--) {
            flatChunkGeneratorSettings.getLayers().add(flatWorldLayers[i]);
        }

        flatChunkGeneratorSettings.setBiome(biome);
        flatChunkGeneratorSettings.processLayers();

        for (String string2 : list) {
            flatChunkGeneratorSettings.getFeatures().put(string2, Maps.newHashMap());
        }

        PRESETS.add(new PresetsScreen.FlatWorldPreset(itemLike.asItem(), string, flatChunkGeneratorSettings.toString()));
    }

    static {
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.classic_flat"),
            Blocks.GRASS_BLOCK,
            Biomes.PLAINS,
            Arrays.asList("village"),
            new FlatWorldLayer(1, Blocks.GRASS_BLOCK),
            new FlatWorldLayer(2, Blocks.DIRT),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.tunnelers_dream"),
            Blocks.STONE,
            Biomes.EXTREME_HILLS,
            Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"),
            new FlatWorldLayer(1, Blocks.GRASS_BLOCK),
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
            Blocks.GRASS,
            Biomes.PLAINS,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"),
            new FlatWorldLayer(1, Blocks.GRASS_BLOCK),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(59, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addFlatWorldPreset(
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
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.bottomless_pit"),
            Items.FEATHER,
            Biomes.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Blocks.GRASS_BLOCK),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(2, Blocks.COBBLESTONE)
        );
        addFlatWorldPreset(
            I18n.translate("createWorld.customize.preset.desert"),
            Blocks.SAND,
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
            Blocks.BARRIER,
            Biomes.VOID,
            Arrays.asList("decoration"),
            new FlatWorldLayer(1, Blocks.AIR)
        );
    }

    @Environment(EnvType.CLIENT)
    class C_42029325 extends EntryListWidget<PresetsScreen.PresetsListWidget> {
        public C_42029325() {
            super(PresetsScreen.this.minecraft, PresetsScreen.this.width, PresetsScreen.this.height, 80, PresetsScreen.this.height - 37, 24);

            for (int i = 0; i < PresetsScreen.PRESETS.size(); i++) {
                this.add(PresetsScreen.this.new PresetsListWidget());
            }
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return i == PresetsScreen.this.f_50870228;
        }

        @Override
        protected void m_59847856(int i) {
            PresetsScreen.this.f_50870228 = MathHelper.clamp(PresetsScreen.this.f_50870228 + i, 0, this.size() - 1);
            if (PresetsScreen.this.f_50870228 > -1 && PresetsScreen.this.f_50870228 < PresetsScreen.PRESETS.size()) {
                this.m_05038732(this.getChildren().get(PresetsScreen.this.f_50870228));
            }

            PresetsScreen.this.activateSelectButtonIfPresetSelected();
        }

        @Override
        protected boolean m_19054968() {
            return PresetsScreen.this.getFocused() == this;
        }

        @Override
        public boolean m_09071144() {
            return true;
        }

        @Override
        public void changeFocus(boolean bl) {
            if (bl && PresetsScreen.this.f_50870228 < 0) {
                PresetsScreen.this.f_50870228 = 0;
                PresetsScreen.this.activateSelectButtonIfPresetSelected();
            }
        }

        @Override
        public boolean keyPressed(int i, int j, int k) {
            if (super.keyPressed(i, j, k)) {
                return true;
            }

            if ((i == 257 || i == 335) && PresetsScreen.this.f_50870228 > -1 && PresetsScreen.this.f_50870228 < PresetsScreen.PRESETS.size()) {
                this.getChildren().get(PresetsScreen.this.f_50870228).m_93787358();
            }

            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    static class FlatWorldPreset {
        public final Item presetItem;
        public final String presetName;
        public final String presetLayers;

        public FlatWorldPreset(Item item, String string, String string2) {
            this.presetItem = item;
            this.presetName = string;
            this.presetLayers = string2;
        }
    }

    @Environment(EnvType.CLIENT)
    public class PresetsListWidget extends EntryListWidget.Entry<PresetsScreen.PresetsListWidget> {
        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            PresetsScreen.FlatWorldPreset flatWorldPreset = PresetsScreen.PRESETS.get(this.index);
            this.renderEntry(this.getX(), this.getY(), flatWorldPreset.presetItem);
            PresetsScreen.this.textRenderer.draw(flatWorldPreset.presetName, this.getX() + 18 + 5, this.getY() + 6, 16777215);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (i == 0) {
                this.m_93787358();
            }

            return false;
        }

        private void m_93787358() {
            PresetsScreen.this.f_50870228 = this.index;
            PresetsScreen.this.activateSelectButtonIfPresetSelected();
            PresetsScreen.this.customPresetField.setText(PresetsScreen.PRESETS.get(this.index).presetLayers);
            PresetsScreen.this.customPresetField.setCursorToStart();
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
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            PresetsScreen.this.minecraft.getTextureManager().bind(GuiElement.STATS_ICONS_LOCATION);
            float f = 0.0078125F;
            float g = 0.0078125F;
            int m = 18;
            int n = 18;
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(i + 0, j + 18, PresetsScreen.this.drawOffset).texture((k + 0) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 18, j + 18, PresetsScreen.this.drawOffset).texture((k + 18) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 18, j + 0, PresetsScreen.this.drawOffset).texture((k + 18) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 0, j + 0, PresetsScreen.this.drawOffset).texture((k + 0) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
            tessellator.end();
        }
    }
}

