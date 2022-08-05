package net.minecraft.client.gui.screens;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FlatLevelGeneratorPresetTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class PresetFlatWorldScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SLOT_TEX_SIZE = 128;
    private static final int SLOT_BG_SIZE = 18;
    private static final int SLOT_STAT_HEIGHT = 20;
    private static final int SLOT_BG_X = 1;
    private static final int SLOT_BG_Y = 1;
    private static final int SLOT_FG_X = 2;
    private static final int SLOT_FG_Y = 2;
    private static final ResourceKey<Biome> DEFAULT_BIOME = Biomes.PLAINS;
    public static final Component UNKNOWN_PRESET = Component.translatable("flat_world_preset.unknown");
    /**
     * The parent GUI
     */
    private final CreateFlatWorldScreen parent;
    private Component shareText;
    private Component listText;
    private PresetFlatWorldScreen.PresetsList list;
    private Button selectButton;
    EditBox export;
    FlatLevelGeneratorSettings settings;

    public PresetFlatWorldScreen(CreateFlatWorldScreen parent) {
        super(Component.translatable("createWorld.customize.presets.title"));
        this.parent = parent;
    }

    @Nullable
    private static FlatLayerInfo getLayerInfoFromString(String layerInfo, int currentHeight) {
        String[] strings = layerInfo.split("\\*", 2);
        int i;
        if (strings.length == 2) {
            try {
                i = Math.max(Integer.parseInt(strings[0]), 0);
            } catch (NumberFormatException numberFormatException) {
                LOGGER.error("Error while parsing flat world string => {}", numberFormatException.getMessage());
                return null;
            }
        } else {
            i = 1;
        }

        int k = Math.min(currentHeight + i, DimensionType.Y_SIZE);
        int l = k - currentHeight;
        String string = strings[strings.length - 1];

        Block block;
        try {
            block = Registry.BLOCK.getOptional(new ResourceLocation(string)).orElse(null);
        } catch (Exception exception) {
            LOGGER.error("Error while parsing flat world string => {}", exception.getMessage());
            return null;
        }

        if (block == null) {
            LOGGER.error("Error while parsing flat world string => Unknown block, {}", string);
            return null;
        } else {
            return new FlatLayerInfo(l, block);
        }
    }

    private static List<FlatLayerInfo> getLayersInfoFromString(String layerInfo) {
        List<FlatLayerInfo> list = Lists.newArrayList();
        String[] strings = layerInfo.split(",");
        int i = 0;

        for (String string : strings) {
            FlatLayerInfo flatLayerInfo = getLayerInfoFromString(string, i);
            if (flatLayerInfo == null) {
                return Collections.emptyList();
            }

            list.add(flatLayerInfo);
            i += flatLayerInfo.getHeight();
        }

        return list;
    }

    public static FlatLevelGeneratorSettings fromString(
        Registry<Biome> biomeRegistry, Registry<StructureSet> structureSetRegistry, String settings, FlatLevelGeneratorSettings layerGenerationSettings
    ) {
        Iterator<String> iterator = Splitter.on(';').split(settings).iterator();
        if (!iterator.hasNext()) {
            return FlatLevelGeneratorSettings.getDefault(biomeRegistry, structureSetRegistry);
        }

        List<FlatLayerInfo> list = getLayersInfoFromString(iterator.next());
        if (list.isEmpty()) {
            return FlatLevelGeneratorSettings.getDefault(biomeRegistry, structureSetRegistry);
        }

        FlatLevelGeneratorSettings flatLevelGeneratorSettings = layerGenerationSettings.withLayers(list, layerGenerationSettings.structureOverrides());
        ResourceKey<Biome> resourceKey = DEFAULT_BIOME;
        if (iterator.hasNext()) {
            try {
                ResourceLocation resourceLocation = new ResourceLocation(iterator.next());
                resourceKey = ResourceKey.create(Registry.BIOME_REGISTRY, resourceLocation);
                biomeRegistry.getOptional(resourceKey).orElseThrow(() -> new IllegalArgumentException("Invalid Biome: " + resourceLocation));
            } catch (Exception exception) {
                LOGGER.error("Error while parsing flat world string => {}", exception.getMessage());
                resourceKey = DEFAULT_BIOME;
            }
        }

        flatLevelGeneratorSettings.setBiome(biomeRegistry.getOrCreateHolderOrThrow(resourceKey));
        return flatLevelGeneratorSettings;
    }

    static String save(FlatLevelGeneratorSettings levelGeneratorSettings) {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < levelGeneratorSettings.getLayersInfo().size(); i++) {
            if (i > 0) {
                stringBuilder.append(",");
            }

            stringBuilder.append(levelGeneratorSettings.getLayersInfo().get(i));
        }

        stringBuilder.append(";");
        stringBuilder.append(
            levelGeneratorSettings.getBiome().unwrapKey().map(ResourceKey::location).orElseThrow(() -> new IllegalStateException("Biome not registered"))
        );
        return stringBuilder.toString();
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.shareText = Component.translatable("createWorld.customize.presets.share");
        this.listText = Component.translatable("createWorld.customize.presets.list");
        this.export = new EditBox(this.font, 50, 40, this.width - 100, 20, this.shareText);
        this.export.setMaxLength(1230);
        RegistryAccess registryAccess = this.parent.parent.worldGenSettingsComponent.registryHolder();
        Registry<Biome> registry = registryAccess.registryOrThrow(Registry.BIOME_REGISTRY);
        Registry<StructureSet> registry2 = registryAccess.registryOrThrow(Registry.STRUCTURE_SET_REGISTRY);
        this.export.setValue(save(this.parent.settings()));
        this.settings = this.parent.settings();
        this.addWidget(this.export);
        this.list = new PresetFlatWorldScreen.PresetsList(this.parent.parent.worldGenSettingsComponent.registryHolder());
        this.addWidget(this.list);
        this.selectButton = this.addRenderableWidget(
            new Button(this.width / 2 - 155, this.height - 28, 150, 20, Component.translatable("createWorld.customize.presets.select"), button -> {
                FlatLevelGeneratorSettings flatLevelGeneratorSettings = fromString(registry, registry2, this.export.getValue(), this.settings);
                this.parent.setConfig(flatLevelGeneratorSettings);
                this.minecraft.setScreen(this.parent);
            })
        );
        this.addRenderableWidget(
            new Button(this.width / 2 + 5, this.height - 28, 150, 20, CommonComponents.GUI_CANCEL, button -> this.minecraft.setScreen(this.parent))
        );
        this.updateButtonValidity(this.list.getSelected() != null);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return this.list.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        String string = this.export.getValue();
        this.init(minecraft, width, height);
        this.export.setValue(string);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        this.list.render(poseStack, mouseX, mouseY, partialTick);
        poseStack.pushPose();
        poseStack.translate(0.0, 0.0, 400.0);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 8, 16777215);
        drawString(poseStack, this.font, this.shareText, 50, 30, 10526880);
        drawString(poseStack, this.font, this.listText, 50, 70, 10526880);
        poseStack.popPose();
        this.export.render(poseStack, mouseX, mouseY, partialTick);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    @Override
    public void tick() {
        this.export.tick();
        super.tick();
    }

    public void updateButtonValidity(boolean valid) {
        this.selectButton.active = valid || this.export.getValue().length() > 1;
    }

    @Environment(EnvType.CLIENT)
    class PresetsList extends ObjectSelectionList<PresetFlatWorldScreen.PresetsList.Entry> {
        public PresetsList(RegistryAccess registryAccess) {
            super(
                PresetFlatWorldScreen.this.minecraft,
                PresetFlatWorldScreen.this.width,
                PresetFlatWorldScreen.this.height,
                80,
                PresetFlatWorldScreen.this.height - 37,
                24
            );

            for (Holder<FlatLevelGeneratorPreset> holder : registryAccess.registryOrThrow(Registry.FLAT_LEVEL_GENERATOR_PRESET_REGISTRY)
                .getTagOrEmpty(FlatLevelGeneratorPresetTags.VISIBLE)) {
                this.addEntry(new PresetFlatWorldScreen.PresetsList.Entry(holder));
            }
        }

        public void setSelected(@Nullable PresetFlatWorldScreen.PresetsList.Entry entry) {
            super.setSelected(entry);
            PresetFlatWorldScreen.this.updateButtonValidity(entry != null);
        }

        @Override
        protected boolean isFocused() {
            return PresetFlatWorldScreen.this.getFocused() == this;
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (super.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }

            if ((keyCode == 257 || keyCode == 335) && this.getSelected() != null) {
                this.getSelected().select();
            }

            return false;
        }

        @Environment(EnvType.CLIENT)
        public class Entry extends ObjectSelectionList.Entry<PresetFlatWorldScreen.PresetsList.Entry> {
            private final FlatLevelGeneratorPreset preset;
            private final Component name;

            public Entry(Holder<FlatLevelGeneratorPreset> presetHolder) {
                this.preset = presetHolder.value();
                this.name = presetHolder.unwrapKey()
                    .map(resourceKey -> Component.translatable(resourceKey.location().toLanguageKey("flat_world_preset")))
                    .orElse(PresetFlatWorldScreen.UNKNOWN_PRESET);
            }

            @Override
            public void render(
                PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
            ) {
                this.blitSlot(poseStack, left, top, this.preset.displayItem().value());
                PresetFlatWorldScreen.this.font.draw(poseStack, this.name, left + 18 + 5, top + 6, 16777215);
            }

            @Override
            public boolean mouseClicked(double mouseX, double mouseY, int button) {
                if (button == 0) {
                    this.select();
                }

                return false;
            }

            void select() {
                PresetsList.this.setSelected(this);
                PresetFlatWorldScreen.this.settings = this.preset.settings();
                PresetFlatWorldScreen.this.export.setValue(PresetFlatWorldScreen.save(PresetFlatWorldScreen.this.settings));
                PresetFlatWorldScreen.this.export.moveCursorToStart();
            }

            private void blitSlot(PoseStack poseStack, int x, int y, Item item) {
                this.blitSlotBg(poseStack, x + 1, y + 1);
                PresetFlatWorldScreen.this.itemRenderer.renderGuiItem(new ItemStack(item), x + 2, y + 2);
            }

            private void blitSlotBg(PoseStack poseStack, int x, int y) {
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                RenderSystem.setShaderTexture(0, GuiComponent.STATS_ICON_LOCATION);
                GuiComponent.blit(poseStack, x, y, PresetFlatWorldScreen.this.getBlitOffset(), 0.0F, 0.0F, 18, 18, 128, 128);
            }

            @Override
            public Component getNarration() {
                return Component.translatable("narrator.select", this.name);
            }
        }
    }
}

