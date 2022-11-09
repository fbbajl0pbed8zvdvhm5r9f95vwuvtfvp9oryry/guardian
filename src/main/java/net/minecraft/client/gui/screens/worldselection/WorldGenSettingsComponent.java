package net.minecraft.client.gui.screens.worldselection;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import java.io.BufferedReader;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.WorldPresetTags;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.lwjgl.PointerBuffer;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldGenSettingsComponent implements Renderable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component CUSTOM_WORLD_DESCRIPTION = Component.translatable("generator.custom");
    private static final Component AMPLIFIED_HELP_TEXT = Component.translatable("generator.minecraft.amplified.info");
    private static final Component MAP_FEATURES_INFO = Component.translatable("selectWorld.mapFeatures.info");
    private static final Component SELECT_FILE_PROMPT = Component.translatable("selectWorld.import_worldgen_settings.select_file");
    private MultiLineLabel amplifiedWorldInfo;
    private Font font;
    private int width;
    private EditBox seedEdit;
    private CycleButton<Boolean> featuresButton;
    private CycleButton<Boolean> bonusItemsButton;
    private CycleButton<Holder<WorldPreset>> typeButton;
    private Button customWorldDummyButton;
    private Button customizeTypeButton;
    private Button importSettingsButton;
    private WorldCreationContext settings;
    private Optional<Holder<WorldPreset>> preset;
    private long seed;

    public WorldGenSettingsComponent(WorldCreationContext worldCreationContext, Optional<ResourceKey<WorldPreset>> optional, long l) {
        this.amplifiedWorldInfo = MultiLineLabel.EMPTY;
        this.settings = worldCreationContext;
        this.preset = findPreset(worldCreationContext, optional);
        this.seed = l;
    }

    public WorldGenSettingsComponent(WorldCreationContext worldCreationContext, Optional<ResourceKey<WorldPreset>> optional) {
        this.amplifiedWorldInfo = MultiLineLabel.EMPTY;
        this.settings = worldCreationContext;
        this.preset = findPreset(worldCreationContext, optional);
        this.seed = WorldOptions.randomSeed();
    }

    private static Optional<Holder<WorldPreset>> findPreset(WorldCreationContext worldCreationContext, Optional<ResourceKey<WorldPreset>> optional) {
        return optional.flatMap((resourceKey) -> {
            return worldCreationContext.worldgenLoadContext().registryOrThrow(Registries.WORLD_PRESET).getHolder(resourceKey);
        });
    }

    public void init(CreateWorldScreen createWorldScreen, Minecraft minecraft, Font font) {
        this.font = font;
        this.width = createWorldScreen.width;
        this.seedEdit = new EditBox(this.font, this.width / 2 - 100, 60, 200, 20, Component.translatable("selectWorld.enterSeed"));
        this.seedEdit.setValue(Long.toString(this.seed));
        this.seedEdit.setResponder((string) -> {
            this.seed = WorldOptions.parseSeedOrElseRandom(this.seedEdit.getValue());
        });
        createWorldScreen.addWidget(this.seedEdit);
        int i = this.width / 2 - 155;
        int j = this.width / 2 + 5;
        this.featuresButton = (CycleButton)createWorldScreen.addRenderableWidget(CycleButton.onOffBuilder(this.settings.options().generateStructures()).withCustomNarration((cycleButton) -> {
            return CommonComponents.joinForNarration(cycleButton.createDefaultNarrationMessage(), Component.translatable("selectWorld.mapFeatures.info"));
        }).create(i, 100, 150, 20, Component.translatable("selectWorld.mapFeatures"), (cycleButton, boolean_) -> {
            this.updateSettings((worldOptions) -> {
                return worldOptions.withStructures(boolean_);
            });
        }));
        this.featuresButton.visible = false;
        Registry<WorldPreset> registry = this.settings.worldgenLoadContext().registryOrThrow(Registries.WORLD_PRESET);
        List<Holder<WorldPreset>> list = (List)getNonEmptyList(registry, WorldPresetTags.NORMAL).orElseGet(() -> {
            return (List)registry.holders().collect(Collectors.toUnmodifiableList());
        });
        List<Holder<WorldPreset>> list2 = (List)getNonEmptyList(registry, WorldPresetTags.EXTENDED).orElse(list);
        this.typeButton = (CycleButton)createWorldScreen.addRenderableWidget(CycleButton.builder(WorldGenSettingsComponent::describePreset).withValues(list, list2).withCustomNarration((cycleButton) -> {
            return isAmplified((Holder)cycleButton.getValue()) ? CommonComponents.joinForNarration(cycleButton.createDefaultNarrationMessage(), AMPLIFIED_HELP_TEXT) : cycleButton.createDefaultNarrationMessage();
        }).create(j, 100, 150, 20, Component.translatable("selectWorld.mapType"), (cycleButton, holder) -> {
            this.preset = Optional.of(holder);
            this.updateSettings((frozen, worldDimensions) -> {
                return ((WorldPreset)holder.value()).createWorldDimensions();
            });
            createWorldScreen.refreshWorldGenSettingsVisibility();
        }));
        Optional var10000 = this.preset;
        CycleButton var10001 = this.typeButton;
        Objects.requireNonNull(var10001);
        var10000.ifPresent(var10001::setValue);
        this.typeButton.visible = false;
        this.customWorldDummyButton = (Button)createWorldScreen.addRenderableWidget(Button.builder(CommonComponents.optionNameValue(Component.translatable("selectWorld.mapType"), CUSTOM_WORLD_DESCRIPTION), (button) -> {
        }).bounds(j, 100, 150, 20).build());
        this.customWorldDummyButton.active = false;
        this.customWorldDummyButton.visible = false;
        this.customizeTypeButton = (Button)createWorldScreen.addRenderableWidget(Button.builder(Component.translatable("selectWorld.customizeType"), (button) -> {
            PresetEditor presetEditor = (PresetEditor)PresetEditor.EDITORS.get(this.preset.flatMap(Holder::unwrapKey));
            if (presetEditor != null) {
                minecraft.setScreen(presetEditor.createEditScreen(createWorldScreen, this.settings));
            }

        }).bounds(j, 120, 150, 20).build());
        this.customizeTypeButton.visible = false;
        this.bonusItemsButton = (CycleButton)createWorldScreen.addRenderableWidget(CycleButton.onOffBuilder(this.settings.options().generateBonusChest() && !createWorldScreen.hardCore).create(i, 151, 150, 20, Component.translatable("selectWorld.bonusItems"), (cycleButton, boolean_) -> {
            this.updateSettings((worldOptions) -> {
                return worldOptions.withBonusChest(boolean_);
            });
        }));
        this.bonusItemsButton.visible = false;
        this.importSettingsButton = (Button)createWorldScreen.addRenderableWidget(Button.builder(Component.translatable("selectWorld.import_worldgen_settings"), (button) -> {
            String string = TinyFileDialogs.tinyfd_openFileDialog((CharSequence)SELECT_FILE_PROMPT.getString(), (CharSequence)null, (PointerBuffer)null, (CharSequence)null, false);
            if (string != null) {
                DynamicOps<JsonElement> dynamicOps = RegistryOps.create(JsonOps.INSTANCE, (HolderLookup.Provider)this.settings.worldgenLoadContext());

                DataResult dataResult3;
                try {
                    BufferedReader bufferedReader = Files.newBufferedReader(Paths.get(string));

                    try {
                        JsonElement jsonElement = JsonParser.parseReader((Reader)bufferedReader);
                        dataResult3 = WorldGenSettings.CODEC.parse(dynamicOps, jsonElement);
                    } catch (Throwable var11) {
                        if (bufferedReader != null) {
                            try {
                                bufferedReader.close();
                            } catch (Throwable var10) {
                                var11.addSuppressed(var10);
                            }
                        }

                        throw var11;
                    }

                    if (bufferedReader != null) {
                        bufferedReader.close();
                    }
                } catch (Exception var12) {
                    dataResult3 = DataResult.error("Failed to parse file: " + var12.getMessage());
                }

                if (dataResult3.error().isPresent()) {
                    Component component = Component.translatable("selectWorld.import_worldgen_settings.failure");
                    String string2 = ((DataResult.PartialResult)dataResult3.error().get()).message();
                    LOGGER.error((String)"Error parsing world settings: {}", (Object)string2);
                    Component component2 = Component.literal(string2);
                    minecraft.getToasts().addToast(SystemToast.multiline(minecraft, SystemToast.SystemToastIds.WORLD_GEN_SETTINGS_TRANSFER, component, component2));
                } else {
                    Lifecycle lifecycle = dataResult3.lifecycle();
                    Logger var10001 = LOGGER;
                    Objects.requireNonNull(var10001);
                    dataResult3.resultOrPartial(var10001::error).ifPresent((worldGenSettings) -> {
                        WorldOpenFlows.confirmWorldCreation(minecraft, createWorldScreen, lifecycle, () -> {
                            this.importSettings(worldGenSettings.options(), worldGenSettings.dimensions());
                        });
                    });
                }
            }
        }).bounds(i, 185, 150, 20).build());
        this.importSettingsButton.visible = false;
        this.amplifiedWorldInfo = MultiLineLabel.create(font, AMPLIFIED_HELP_TEXT, this.typeButton.getWidth());
    }

    private static Optional<List<Holder<WorldPreset>>> getNonEmptyList(Registry<WorldPreset> registry, TagKey<WorldPreset> tagKey) {
        return registry.getTag(tagKey).map((named) -> {
            return named.stream().toList();
        }).filter((list) -> {
            return !list.isEmpty();
        });
    }

    private static boolean isAmplified(Holder<WorldPreset> holder) {
        return holder.unwrapKey().filter((resourceKey) -> {
            return resourceKey.equals(WorldPresets.AMPLIFIED);
        }).isPresent();
    }

    private static Component describePreset(Holder<WorldPreset> holder) {
        return (Component)holder.unwrapKey().map((resourceKey) -> {
            return Component.translatable(resourceKey.location().toLanguageKey("generator"));
        }).orElse(CUSTOM_WORLD_DESCRIPTION);
    }

    private void importSettings(WorldOptions worldOptions, WorldDimensions worldDimensions) {
        this.settings = this.settings.withSettings(worldOptions, worldDimensions);
        this.preset = findPreset(this.settings, WorldPresets.fromSettings(worldDimensions.dimensions()));
        this.selectWorldTypeButton(true);
        this.seed = worldOptions.seed();
        this.seedEdit.setValue(Long.toString(this.seed));
    }

    public void tick() {
        this.seedEdit.tick();
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        if (this.featuresButton.visible) {
            this.font.drawShadow(poseStack, MAP_FEATURES_INFO, (float)(this.width / 2 - 150), 122.0F, -6250336);
        }

        this.seedEdit.render(poseStack, i, j, f);
        if (this.preset.filter(WorldGenSettingsComponent::isAmplified).isPresent()) {
            MultiLineLabel var10000 = this.amplifiedWorldInfo;
            int var10002 = this.typeButton.getX() + 2;
            int var10003 = this.typeButton.getY() + 22;
            Objects.requireNonNull(this.font);
            var10000.renderLeftAligned(poseStack, var10002, var10003, 9, 10526880);
        }

    }

    void updateSettings(WorldCreationContext.DimensionsUpdater dimensionsUpdater) {
        this.settings = this.settings.withDimensions(dimensionsUpdater);
    }

    private void updateSettings(WorldCreationContext.OptionsModifier optionsModifier) {
        this.settings = this.settings.withOptions(optionsModifier);
    }

    void updateSettings(WorldCreationContext worldCreationContext) {
        this.settings = worldCreationContext;
    }

    public WorldOptions createFinalOptions(boolean bl, boolean bl2) {
        long l = WorldOptions.parseSeedOrElseRandom(this.seedEdit.getValue());
        WorldOptions worldOptions = this.settings.options();
        if (bl || bl2) {
            worldOptions = worldOptions.withBonusChest(false);
        }

        if (bl) {
            worldOptions = worldOptions.withStructures(false);
        }

        return worldOptions.withSeed(l);
    }

    public boolean isDebug() {
        return this.settings.selectedDimensions().isDebug();
    }

    public void setVisibility(boolean bl) {
        this.selectWorldTypeButton(bl);
        if (this.isDebug()) {
            this.featuresButton.visible = false;
            this.bonusItemsButton.visible = false;
            this.customizeTypeButton.visible = false;
            this.importSettingsButton.visible = false;
        } else {
            this.featuresButton.visible = bl;
            this.bonusItemsButton.visible = bl;
            this.customizeTypeButton.visible = bl && PresetEditor.EDITORS.containsKey(this.preset.flatMap(Holder::unwrapKey));
            this.importSettingsButton.visible = bl;
        }

        this.seedEdit.setVisible(bl);
    }

    private void selectWorldTypeButton(boolean bl) {
        if (this.preset.isPresent()) {
            this.typeButton.visible = bl;
            this.customWorldDummyButton.visible = false;
        } else {
            this.typeButton.visible = false;
            this.customWorldDummyButton.visible = bl;
        }

    }

    public WorldCreationContext settings() {
        return this.settings;
    }

    public RegistryAccess registryHolder() {
        return this.settings.worldgenLoadContext();
    }

    public void switchToHardcore() {
        this.bonusItemsButton.active = false;
        this.bonusItemsButton.setValue(false);
    }

    public void switchOutOfHardcode() {
        this.bonusItemsButton.active = true;
        this.bonusItemsButton.setValue(this.settings.options().generateBonusChest());
    }
}

