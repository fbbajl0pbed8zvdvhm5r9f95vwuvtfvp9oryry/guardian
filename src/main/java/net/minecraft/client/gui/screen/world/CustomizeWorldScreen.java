package net.minecraft.client.gui.screen.world;

import com.google.common.base.Predicate;
import com.google.common.primitives.Floats;
import java.util.Locale;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions;

@Environment(EnvType.CLIENT)
public class CustomizeWorldScreen extends Screen implements GeneratorOptionSlider.ValueFormatter, OverworldGeneratorOptionsWidget.Controller {
    private final CreateWorldScreen parentScreen;
    protected String title = "Customize World Settings";
    protected String pageTitle = "Page 1 of 3";
    protected String pageDescription = "Basic Settings";
    protected String[] pageDescriptions = new String[4];
    private OverworldGeneratorOptionsWidget overworldGeneratorOptions;
    private ButtonWidget doneButton;
    private ButtonWidget randomizeButton;
    private ButtonWidget defaultsButton;
    private ButtonWidget prevPageButton;
    private ButtonWidget nextPageButton;
    private ButtonWidget confirmYesButton;
    private ButtonWidget confirmNoButton;
    private ButtonWidget presetsButton;
    private boolean defaultsButtonActive;
    private int queuedButtonId;
    private boolean skipNextClick;
    private final Predicate<String> floatValidator = new Predicate<String>() {
        public boolean apply(@Nullable String string) {
            Float float_ = Floats.tryParse(string);
            return string.isEmpty() || float_ != null && Floats.isFinite(float_) && float_ >= 0.0F;
        }
    };
    private final OverworldGeneratorOptions.Builder defaultOverworldGeneratorOptions = new OverworldGeneratorOptions.Builder();
    private OverworldGeneratorOptions.Builder selectedOverworldGeneratorOptions;
    private final Random random = new Random();

    public CustomizeWorldScreen(Screen screen, String string) {
        this.parentScreen = (CreateWorldScreen)screen;
        this.selectOverworldGeneratorOptions(string);
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.overworldGeneratorOptions;
    }

    @Override
    protected void init() {
        int i = 0;
        int j = 0;
        if (this.overworldGeneratorOptions != null) {
            i = this.overworldGeneratorOptions.getPage();
            j = this.overworldGeneratorOptions.getScrollAmount();
        }

        this.title = I18n.translate("options.customizeTitle");
        this.prevPageButton = this.addButton(new ButtonWidget(302, 20, 5, 80, 20, I18n.translate("createWorld.customize.custom.prev")) {
            @Override
            public void click(double d, double e) {
                CustomizeWorldScreen.this.overworldGeneratorOptions.prevPage();
                CustomizeWorldScreen.this.updatePageIndicators();
            }
        });
        this.nextPageButton = this.addButton(new ButtonWidget(303, this.width - 100, 5, 80, 20, I18n.translate("createWorld.customize.custom.next")) {
            @Override
            public void click(double d, double e) {
                CustomizeWorldScreen.this.overworldGeneratorOptions.nextPage();
                CustomizeWorldScreen.this.updatePageIndicators();
            }
        });
        this.defaultsButton = this.addButton(
            new ButtonWidget(304, this.width / 2 - 187, this.height - 27, 90, 20, I18n.translate("createWorld.customize.custom.defaults")) {
                @Override
                public void click(double d, double e) {
                    if (CustomizeWorldScreen.this.defaultsButtonActive) {
                        CustomizeWorldScreen.this.queueButtonClick(304);
                    }
                }
            }
        );
        this.randomizeButton = this.addButton(
            new ButtonWidget(301, this.width / 2 - 92, this.height - 27, 90, 20, I18n.translate("createWorld.customize.custom.randomize")) {
                @Override
                public void click(double d, double e) {
                    for (int i = 0; i < CustomizeWorldScreen.this.overworldGeneratorOptions.children().size(); i++) {
                        OverworldGeneratorOptionsWidget.GeneratorOptionsEntry generatorOptionsEntry = CustomizeWorldScreen.this.overworldGeneratorOptions
                            .children()
                            .get(i);
                        GuiEventListener guiEventListener = generatorOptionsEntry.getLeft();
                        if (guiEventListener instanceof ButtonWidget) {
                            ButtonWidget buttonWidget = (ButtonWidget)guiEventListener;
                            if (buttonWidget instanceof GeneratorOptionSlider) {
                                double f = ((GeneratorOptionSlider)buttonWidget).getAmount() * (0.75F + CustomizeWorldScreen.this.random.nextFloat() * 0.5F)
                                    + (CustomizeWorldScreen.this.random.nextFloat() * 0.1F - 0.05F);
                                ((GeneratorOptionSlider)buttonWidget).setAmount(MathHelper.clamp(f, 0.0, 1.0));
                            } else if (buttonWidget instanceof GeneratorOptionToggle) {
                                ((GeneratorOptionToggle)buttonWidget).setValue(CustomizeWorldScreen.this.random.nextBoolean());
                            }
                        }

                        GuiEventListener guiEventListener2 = generatorOptionsEntry.getRight();
                        if (guiEventListener2 instanceof ButtonWidget) {
                            ButtonWidget buttonWidget2 = (ButtonWidget)guiEventListener2;
                            if (buttonWidget2 instanceof GeneratorOptionSlider) {
                                double g = ((GeneratorOptionSlider)buttonWidget2).getAmount() * (0.75F + CustomizeWorldScreen.this.random.nextFloat() * 0.5F)
                                    + (CustomizeWorldScreen.this.random.nextFloat() * 0.1F - 0.05F);
                                ((GeneratorOptionSlider)buttonWidget2).setAmount(MathHelper.clamp(g, 0.0, 1.0));
                            } else if (buttonWidget2 instanceof GeneratorOptionToggle) {
                                ((GeneratorOptionToggle)buttonWidget2).setValue(CustomizeWorldScreen.this.random.nextBoolean());
                            }
                        }
                    }
                }
            }
        );
        this.presetsButton = this.addButton(
            new ButtonWidget(305, this.width / 2 + 3, this.height - 27, 90, 20, I18n.translate("createWorld.customize.custom.presets")) {
                @Override
                public void click(double d, double e) {
                    CustomizeWorldScreen.this.minecraft.openScreen(new CustomizeWorldPresetsScreen(CustomizeWorldScreen.this));
                }
            }
        );
        this.doneButton = this.addButton(new ButtonWidget(300, this.width / 2 + 98, this.height - 27, 90, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                CustomizeWorldScreen.this.m_17254699();
            }
        });
        this.defaultsButton.active = this.defaultsButtonActive;
        this.confirmYesButton = new ButtonWidget(306, this.width / 2 - 55, 160, 50, 20, I18n.translate("gui.yes")) {
            @Override
            public void click(double d, double e) {
                CustomizeWorldScreen.this.toggleDefaults();
            }
        };
        this.confirmYesButton.visible = false;
        this.addButton(this.confirmYesButton);
        this.confirmNoButton = new ButtonWidget(307, this.width / 2 + 5, 160, 50, 20, I18n.translate("gui.no")) {
            @Override
            public void click(double d, double e) {
                CustomizeWorldScreen.this.queuedButtonId = 0;
                CustomizeWorldScreen.this.toggleDefaults();
            }
        };
        this.confirmNoButton.visible = false;
        this.addButton(this.confirmNoButton);
        if (this.queuedButtonId != 0) {
            this.confirmYesButton.visible = true;
            this.confirmNoButton.visible = true;
        }

        this.updateOverworldGeneratorOptions();
        if (i != 0) {
            this.overworldGeneratorOptions.selectPage(i);
            this.overworldGeneratorOptions.scroll(j);
            this.updatePageIndicators();
        }

        this.children.add(this.overworldGeneratorOptions);
    }

    private void m_17254699() {
        this.parentScreen.generatorOptions = this.selectedOverworldGeneratorOptions.toString();
        this.minecraft.openScreen(this.parentScreen);
    }

    private void updateOverworldGeneratorOptions() {
        OverworldGeneratorOptionsWidget.GeneratorOption[] generatorOptions = new OverworldGeneratorOptionsWidget.GeneratorOption[]{
            new OverworldGeneratorOptionsWidget.NumberOption(
                160, I18n.translate("createWorld.customize.custom.seaLevel"), true, this, 1.0F, 255.0F, this.selectedOverworldGeneratorOptions.seaLevel
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                148, I18n.translate("createWorld.customize.custom.useCaves"), true, this.selectedOverworldGeneratorOptions.useCaves
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                150, I18n.translate("createWorld.customize.custom.useStrongholds"), true, this.selectedOverworldGeneratorOptions.useStrongholds
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                151, I18n.translate("createWorld.customize.custom.useVillages"), true, this.selectedOverworldGeneratorOptions.useVillages
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                152, I18n.translate("createWorld.customize.custom.useMineShafts"), true, this.selectedOverworldGeneratorOptions.useMineshafts
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                153, I18n.translate("createWorld.customize.custom.useTemples"), true, this.selectedOverworldGeneratorOptions.useTemples
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                210, I18n.translate("createWorld.customize.custom.useMonuments"), true, this.selectedOverworldGeneratorOptions.useMonuments
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                211, I18n.translate("createWorld.customize.custom.useMansions"), true, this.selectedOverworldGeneratorOptions.useMansions
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                154, I18n.translate("createWorld.customize.custom.useRavines"), true, this.selectedOverworldGeneratorOptions.useRavines
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                149, I18n.translate("createWorld.customize.custom.useDungeons"), true, this.selectedOverworldGeneratorOptions.useDungeons
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                157,
                I18n.translate("createWorld.customize.custom.dungeonChance"),
                true,
                this,
                1.0F,
                100.0F,
                this.selectedOverworldGeneratorOptions.dungeonChance
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                155, I18n.translate("createWorld.customize.custom.useWaterLakes"), true, this.selectedOverworldGeneratorOptions.useWaterLakes
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                158,
                I18n.translate("createWorld.customize.custom.waterLakeChance"),
                true,
                this,
                1.0F,
                100.0F,
                this.selectedOverworldGeneratorOptions.waterLakeChance
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                156, I18n.translate("createWorld.customize.custom.useLavaLakes"), true, this.selectedOverworldGeneratorOptions.useLavaLakes
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                159,
                I18n.translate("createWorld.customize.custom.lavaLakeChance"),
                true,
                this,
                10.0F,
                100.0F,
                this.selectedOverworldGeneratorOptions.lavaLakeChance
            ),
            new OverworldGeneratorOptionsWidget.ToggleOption(
                161, I18n.translate("createWorld.customize.custom.useLavaOceans"), true, this.selectedOverworldGeneratorOptions.useLavaOceans
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                162, I18n.translate("createWorld.customize.custom.fixedBiome"), true, this, -1.0F, 37.0F, this.selectedOverworldGeneratorOptions.fixedBiome
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                163, I18n.translate("createWorld.customize.custom.biomeSize"), true, this, 1.0F, 8.0F, this.selectedOverworldGeneratorOptions.biomeSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                164, I18n.translate("createWorld.customize.custom.riverSize"), true, this, 1.0F, 5.0F, this.selectedOverworldGeneratorOptions.riverSize
            )
        };
        OverworldGeneratorOptionsWidget.GeneratorOption[] generatorOptions2 = new OverworldGeneratorOptionsWidget.GeneratorOption[]{
            new OverworldGeneratorOptionsWidget.Label(416, I18n.translate(Blocks.DIRT.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                165, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.dirtSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                166, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.dirtCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                167, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.dirtMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                168, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.dirtMaxHeight
            ),
            new OverworldGeneratorOptionsWidget.Label(417, I18n.translate(Blocks.GRAVEL.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                169, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.gravelSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                170, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.gravelCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                171,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.gravelMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                172,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.gravelMaxHeight
            ),
            new OverworldGeneratorOptionsWidget.Label(418, I18n.translate(Blocks.GRANITE.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                173, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.graniteSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                174, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.graniteCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                175,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.graniteMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                176,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.graniteMaxHeight
            ),
            new OverworldGeneratorOptionsWidget.Label(419, I18n.translate(Blocks.DIORITE.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                177, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.dioriteSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                178, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.dioriteCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                179,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.dioriteMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                180,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.dioriteMaxHeight
            ),
            new OverworldGeneratorOptionsWidget.Label(420, I18n.translate(Blocks.ANDESITE.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                181, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.andesiteSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                182, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.andesiteCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                183,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.andesiteMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                184,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.andesiteMaxHeight
            ),
            new OverworldGeneratorOptionsWidget.Label(421, I18n.translate(Blocks.COAL_ORE.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                185, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.coalSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                186, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.coalCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                187, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.coalMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                189, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.coalMaxHeight
            ),
            new OverworldGeneratorOptionsWidget.Label(422, I18n.translate(Blocks.IRON_ORE.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                190, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.ironSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                191, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.ironCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                192, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.ironMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                193, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.ironMaxHeight
            ),
            new OverworldGeneratorOptionsWidget.Label(423, I18n.translate(Blocks.GOLD_ORE.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                194, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.goldSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                195, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.goldCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                196, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.goldMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                197, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.goldMaxHeight
            ),
            new OverworldGeneratorOptionsWidget.Label(424, I18n.translate(Blocks.REDSTONE_ORE.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                198, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.redstoneSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                199, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.redstoneCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                200,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.redstoneMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                201,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.redstoneMaxHeight
            ),
            new OverworldGeneratorOptionsWidget.Label(425, I18n.translate(Blocks.DIAMOND_ORE.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                202, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.diamondSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                203, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.diamondCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                204,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.diamondMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                205,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.diamondMaxHeight
            ),
            new OverworldGeneratorOptionsWidget.Label(426, I18n.translate(Blocks.LAPIS_ORE.getTranslationKey()), false),
            null,
            new OverworldGeneratorOptionsWidget.NumberOption(
                206, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.lapisSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                207, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.lapisCount
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                208, I18n.translate("createWorld.customize.custom.center"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.lapisMinHeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                209, I18n.translate("createWorld.customize.custom.spread"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.lapisMaxHeight
            )
        };
        OverworldGeneratorOptionsWidget.GeneratorOption[] generatorOptions3 = new OverworldGeneratorOptionsWidget.GeneratorOption[]{
            new OverworldGeneratorOptionsWidget.NumberOption(
                100,
                I18n.translate("createWorld.customize.custom.mainNoiseScaleX"),
                false,
                this,
                1.0F,
                5000.0F,
                this.selectedOverworldGeneratorOptions.mainNoiseScaleX
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                101,
                I18n.translate("createWorld.customize.custom.mainNoiseScaleY"),
                false,
                this,
                1.0F,
                5000.0F,
                this.selectedOverworldGeneratorOptions.mainNoiseScaleY
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                102,
                I18n.translate("createWorld.customize.custom.mainNoiseScaleZ"),
                false,
                this,
                1.0F,
                5000.0F,
                this.selectedOverworldGeneratorOptions.mainNoiseScaleZ
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                103,
                I18n.translate("createWorld.customize.custom.depthNoiseScaleX"),
                false,
                this,
                1.0F,
                2000.0F,
                this.selectedOverworldGeneratorOptions.depthNoisescaleX
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                104,
                I18n.translate("createWorld.customize.custom.depthNoiseScaleZ"),
                false,
                this,
                1.0F,
                2000.0F,
                this.selectedOverworldGeneratorOptions.depthNoiseScaleZ
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                105,
                I18n.translate("createWorld.customize.custom.depthNoiseScaleExponent"),
                false,
                this,
                0.01F,
                20.0F,
                this.selectedOverworldGeneratorOptions.depthNoiseScaleExponent
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                106, I18n.translate("createWorld.customize.custom.baseSize"), false, this, 1.0F, 25.0F, this.selectedOverworldGeneratorOptions.baseSize
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                107,
                I18n.translate("createWorld.customize.custom.coordinateScale"),
                false,
                this,
                1.0F,
                6000.0F,
                this.selectedOverworldGeneratorOptions.coordinateScale
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                108, I18n.translate("createWorld.customize.custom.heightScale"), false, this, 1.0F, 6000.0F, this.selectedOverworldGeneratorOptions.heightScale
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                109, I18n.translate("createWorld.customize.custom.stretchY"), false, this, 0.01F, 50.0F, this.selectedOverworldGeneratorOptions.stretchY
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                110,
                I18n.translate("createWorld.customize.custom.upperLimitScale"),
                false,
                this,
                1.0F,
                5000.0F,
                this.selectedOverworldGeneratorOptions.upperLimitScale
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                111,
                I18n.translate("createWorld.customize.custom.lowerLimitScale"),
                false,
                this,
                1.0F,
                5000.0F,
                this.selectedOverworldGeneratorOptions.lowerLimitScale
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                112,
                I18n.translate("createWorld.customize.custom.biomeDepthWeight"),
                false,
                this,
                1.0F,
                20.0F,
                this.selectedOverworldGeneratorOptions.biomeDepthWeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                113,
                I18n.translate("createWorld.customize.custom.biomeDepthOffset"),
                false,
                this,
                0.0F,
                20.0F,
                this.selectedOverworldGeneratorOptions.biomeDepthOffset
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                114,
                I18n.translate("createWorld.customize.custom.biomeScaleWeight"),
                false,
                this,
                1.0F,
                20.0F,
                this.selectedOverworldGeneratorOptions.biomeScaleWeight
            ),
            new OverworldGeneratorOptionsWidget.NumberOption(
                115,
                I18n.translate("createWorld.customize.custom.biomeScaleOffset"),
                false,
                this,
                0.0F,
                20.0F,
                this.selectedOverworldGeneratorOptions.biomeScaleOffset
            )
        };
        OverworldGeneratorOptionsWidget.GeneratorOption[] generatorOptions4 = new OverworldGeneratorOptionsWidget.GeneratorOption[]{
            new OverworldGeneratorOptionsWidget.Label(400, I18n.translate("createWorld.customize.custom.mainNoiseScaleX") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                132, String.format(Locale.ROOT, "%5.3f", this.selectedOverworldGeneratorOptions.mainNoiseScaleX), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(401, I18n.translate("createWorld.customize.custom.mainNoiseScaleY") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                133, String.format(Locale.ROOT, "%5.3f", this.selectedOverworldGeneratorOptions.mainNoiseScaleY), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(402, I18n.translate("createWorld.customize.custom.mainNoiseScaleZ") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                134, String.format(Locale.ROOT, "%5.3f", this.selectedOverworldGeneratorOptions.mainNoiseScaleZ), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(403, I18n.translate("createWorld.customize.custom.depthNoiseScaleX") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                135, String.format(Locale.ROOT, "%5.3f", this.selectedOverworldGeneratorOptions.depthNoisescaleX), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(404, I18n.translate("createWorld.customize.custom.depthNoiseScaleZ") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                136, String.format(Locale.ROOT, "%5.3f", this.selectedOverworldGeneratorOptions.depthNoiseScaleZ), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(405, I18n.translate("createWorld.customize.custom.depthNoiseScaleExponent") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                137, String.format(Locale.ROOT, "%2.3f", this.selectedOverworldGeneratorOptions.depthNoiseScaleExponent), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(406, I18n.translate("createWorld.customize.custom.baseSize") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                138, String.format(Locale.ROOT, "%2.3f", this.selectedOverworldGeneratorOptions.baseSize), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(407, I18n.translate("createWorld.customize.custom.coordinateScale") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                139, String.format(Locale.ROOT, "%5.3f", this.selectedOverworldGeneratorOptions.coordinateScale), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(408, I18n.translate("createWorld.customize.custom.heightScale") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                140, String.format(Locale.ROOT, "%5.3f", this.selectedOverworldGeneratorOptions.heightScale), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(409, I18n.translate("createWorld.customize.custom.stretchY") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                141, String.format(Locale.ROOT, "%2.3f", this.selectedOverworldGeneratorOptions.stretchY), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(410, I18n.translate("createWorld.customize.custom.upperLimitScale") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                142, String.format(Locale.ROOT, "%5.3f", this.selectedOverworldGeneratorOptions.upperLimitScale), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(411, I18n.translate("createWorld.customize.custom.lowerLimitScale") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                143, String.format(Locale.ROOT, "%5.3f", this.selectedOverworldGeneratorOptions.lowerLimitScale), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(412, I18n.translate("createWorld.customize.custom.biomeDepthWeight") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                144, String.format(Locale.ROOT, "%2.3f", this.selectedOverworldGeneratorOptions.biomeDepthWeight), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(413, I18n.translate("createWorld.customize.custom.biomeDepthOffset") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                145, String.format(Locale.ROOT, "%2.3f", this.selectedOverworldGeneratorOptions.biomeDepthOffset), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(414, I18n.translate("createWorld.customize.custom.biomeScaleWeight") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                146, String.format(Locale.ROOT, "%2.3f", this.selectedOverworldGeneratorOptions.biomeScaleWeight), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget.Label(415, I18n.translate("createWorld.customize.custom.biomeScaleOffset") + ":", false),
            new OverworldGeneratorOptionsWidget.TextOption(
                147, String.format(Locale.ROOT, "%2.3f", this.selectedOverworldGeneratorOptions.biomeScaleOffset), false, this.floatValidator
            )
        };
        this.overworldGeneratorOptions = new OverworldGeneratorOptionsWidget(
            this.minecraft, this.width, this.height, 32, this.height - 32, 25, this, generatorOptions, generatorOptions2, generatorOptions3, generatorOptions4
        );

        for (int i = 0; i < 4; i++) {
            this.pageDescriptions[i] = I18n.translate("createWorld.customize.custom.page" + i);
        }

        this.updatePageIndicators();
    }

    public String getOverworldGeneratorOptions() {
        return this.selectedOverworldGeneratorOptions.toString().replace("\n", "");
    }

    public void selectOverworldGeneratorOptions(String string) {
        if (string != null && !string.isEmpty()) {
            this.selectedOverworldGeneratorOptions = OverworldGeneratorOptions.Builder.fromJson(string);
        } else {
            this.selectedOverworldGeneratorOptions = new OverworldGeneratorOptions.Builder();
        }
    }

    @Override
    public void setValue(int i, String string) {
        float f = 0.0F;

        try {
            f = Float.parseFloat(string);
        } catch (NumberFormatException var5) {
        }

        float g = 0.0F;
        switch (i) {
            case 132:
                this.selectedOverworldGeneratorOptions.mainNoiseScaleX = MathHelper.clamp(f, 1.0F, 5000.0F);
                g = this.selectedOverworldGeneratorOptions.mainNoiseScaleX;
                break;
            case 133:
                this.selectedOverworldGeneratorOptions.mainNoiseScaleY = MathHelper.clamp(f, 1.0F, 5000.0F);
                g = this.selectedOverworldGeneratorOptions.mainNoiseScaleY;
                break;
            case 134:
                this.selectedOverworldGeneratorOptions.mainNoiseScaleZ = MathHelper.clamp(f, 1.0F, 5000.0F);
                g = this.selectedOverworldGeneratorOptions.mainNoiseScaleZ;
                break;
            case 135:
                this.selectedOverworldGeneratorOptions.depthNoisescaleX = MathHelper.clamp(f, 1.0F, 2000.0F);
                g = this.selectedOverworldGeneratorOptions.depthNoisescaleX;
                break;
            case 136:
                this.selectedOverworldGeneratorOptions.depthNoiseScaleZ = MathHelper.clamp(f, 1.0F, 2000.0F);
                g = this.selectedOverworldGeneratorOptions.depthNoiseScaleZ;
                break;
            case 137:
                this.selectedOverworldGeneratorOptions.depthNoiseScaleExponent = MathHelper.clamp(f, 0.01F, 20.0F);
                g = this.selectedOverworldGeneratorOptions.depthNoiseScaleExponent;
                break;
            case 138:
                this.selectedOverworldGeneratorOptions.baseSize = MathHelper.clamp(f, 1.0F, 25.0F);
                g = this.selectedOverworldGeneratorOptions.baseSize;
                break;
            case 139:
                this.selectedOverworldGeneratorOptions.coordinateScale = MathHelper.clamp(f, 1.0F, 6000.0F);
                g = this.selectedOverworldGeneratorOptions.coordinateScale;
                break;
            case 140:
                this.selectedOverworldGeneratorOptions.heightScale = MathHelper.clamp(f, 1.0F, 6000.0F);
                g = this.selectedOverworldGeneratorOptions.heightScale;
                break;
            case 141:
                this.selectedOverworldGeneratorOptions.stretchY = MathHelper.clamp(f, 0.01F, 50.0F);
                g = this.selectedOverworldGeneratorOptions.stretchY;
                break;
            case 142:
                this.selectedOverworldGeneratorOptions.upperLimitScale = MathHelper.clamp(f, 1.0F, 5000.0F);
                g = this.selectedOverworldGeneratorOptions.upperLimitScale;
                break;
            case 143:
                this.selectedOverworldGeneratorOptions.lowerLimitScale = MathHelper.clamp(f, 1.0F, 5000.0F);
                g = this.selectedOverworldGeneratorOptions.lowerLimitScale;
                break;
            case 144:
                this.selectedOverworldGeneratorOptions.biomeDepthWeight = MathHelper.clamp(f, 1.0F, 20.0F);
                g = this.selectedOverworldGeneratorOptions.biomeDepthWeight;
                break;
            case 145:
                this.selectedOverworldGeneratorOptions.biomeDepthOffset = MathHelper.clamp(f, 0.0F, 20.0F);
                g = this.selectedOverworldGeneratorOptions.biomeDepthOffset;
                break;
            case 146:
                this.selectedOverworldGeneratorOptions.biomeScaleWeight = MathHelper.clamp(f, 1.0F, 20.0F);
                g = this.selectedOverworldGeneratorOptions.biomeScaleWeight;
                break;
            case 147:
                this.selectedOverworldGeneratorOptions.biomeScaleOffset = MathHelper.clamp(f, 0.0F, 20.0F);
                g = this.selectedOverworldGeneratorOptions.biomeScaleOffset;
        }

        if (g != f && f != 0.0F) {
            ((TextFieldWidget)this.overworldGeneratorOptions.getElement(i)).setText(this.formatValue(i, g));
        }

        ((GeneratorOptionSlider)this.overworldGeneratorOptions.getElement(i - 132 + 100)).setValue(g, false);
        if (!this.selectedOverworldGeneratorOptions.equals(this.defaultOverworldGeneratorOptions)) {
            this.updateDefaultsButton(true);
        }
    }

    private void updateDefaultsButton(boolean bl) {
        this.defaultsButtonActive = bl;
        this.defaultsButton.active = bl;
    }

    @Override
    public String formatValue(int i, String string, double d) {
        return string + ": " + this.formatValue(i, d);
    }

    private String formatValue(int i, double d) {
        switch (i) {
            case 100:
            case 101:
            case 102:
            case 103:
            case 104:
            case 107:
            case 108:
            case 110:
            case 111:
            case 132:
            case 133:
            case 134:
            case 135:
            case 136:
            case 139:
            case 140:
            case 142:
            case 143:
                return String.format(Locale.ROOT, "%5.3f", d);
            case 105:
            case 106:
            case 109:
            case 112:
            case 113:
            case 114:
            case 115:
            case 137:
            case 138:
            case 141:
            case 144:
            case 145:
            case 146:
            case 147:
                return String.format(Locale.ROOT, "%2.3f", d);
            case 116:
            case 117:
            case 118:
            case 119:
            case 120:
            case 121:
            case 122:
            case 123:
            case 124:
            case 125:
            case 126:
            case 127:
            case 128:
            case 129:
            case 130:
            case 131:
            case 148:
            case 149:
            case 150:
            case 151:
            case 152:
            case 153:
            case 154:
            case 155:
            case 156:
            case 157:
            case 158:
            case 159:
            case 160:
            case 161:
            default:
                return String.format(Locale.ROOT, "%d", (int)d);
            case 162:
                if (d < 0.0) {
                    return I18n.translate("gui.all");
                } else if ((int)d >= Biome.getId(Biomes.HELL)) {
                    Biome biome = Biome.get((int)d + 2);
                    return biome != null ? biome.getName() : "?";
                } else {
                    Biome biome2 = Biome.get((int)d);
                    return biome2 != null ? biome2.getName() : "?";
                }
        }
    }

    @Override
    public void setValue(int i, boolean bl) {
        switch (i) {
            case 148:
                this.selectedOverworldGeneratorOptions.useCaves = bl;
                break;
            case 149:
                this.selectedOverworldGeneratorOptions.useDungeons = bl;
                break;
            case 150:
                this.selectedOverworldGeneratorOptions.useStrongholds = bl;
                break;
            case 151:
                this.selectedOverworldGeneratorOptions.useVillages = bl;
                break;
            case 152:
                this.selectedOverworldGeneratorOptions.useMineshafts = bl;
                break;
            case 153:
                this.selectedOverworldGeneratorOptions.useTemples = bl;
                break;
            case 154:
                this.selectedOverworldGeneratorOptions.useRavines = bl;
                break;
            case 155:
                this.selectedOverworldGeneratorOptions.useWaterLakes = bl;
                break;
            case 156:
                this.selectedOverworldGeneratorOptions.useLavaLakes = bl;
                break;
            case 161:
                this.selectedOverworldGeneratorOptions.useLavaOceans = bl;
                break;
            case 210:
                this.selectedOverworldGeneratorOptions.useMonuments = bl;
                break;
            case 211:
                this.selectedOverworldGeneratorOptions.useMansions = bl;
        }

        if (!this.selectedOverworldGeneratorOptions.equals(this.defaultOverworldGeneratorOptions)) {
            this.updateDefaultsButton(true);
        }
    }

    @Override
    public void setValue(int i, double d) {
        switch (i) {
            case 100:
                this.selectedOverworldGeneratorOptions.mainNoiseScaleX = (float)d;
                break;
            case 101:
                this.selectedOverworldGeneratorOptions.mainNoiseScaleY = (float)d;
                break;
            case 102:
                this.selectedOverworldGeneratorOptions.mainNoiseScaleZ = (float)d;
                break;
            case 103:
                this.selectedOverworldGeneratorOptions.depthNoisescaleX = (float)d;
                break;
            case 104:
                this.selectedOverworldGeneratorOptions.depthNoiseScaleZ = (float)d;
                break;
            case 105:
                this.selectedOverworldGeneratorOptions.depthNoiseScaleExponent = (float)d;
                break;
            case 106:
                this.selectedOverworldGeneratorOptions.baseSize = (float)d;
                break;
            case 107:
                this.selectedOverworldGeneratorOptions.coordinateScale = (float)d;
                break;
            case 108:
                this.selectedOverworldGeneratorOptions.heightScale = (float)d;
                break;
            case 109:
                this.selectedOverworldGeneratorOptions.stretchY = (float)d;
                break;
            case 110:
                this.selectedOverworldGeneratorOptions.upperLimitScale = (float)d;
                break;
            case 111:
                this.selectedOverworldGeneratorOptions.lowerLimitScale = (float)d;
                break;
            case 112:
                this.selectedOverworldGeneratorOptions.biomeDepthWeight = (float)d;
                break;
            case 113:
                this.selectedOverworldGeneratorOptions.biomeDepthOffset = (float)d;
                break;
            case 114:
                this.selectedOverworldGeneratorOptions.biomeScaleWeight = (float)d;
                break;
            case 115:
                this.selectedOverworldGeneratorOptions.biomeScaleOffset = (float)d;
            case 116:
            case 117:
            case 118:
            case 119:
            case 120:
            case 121:
            case 122:
            case 123:
            case 124:
            case 125:
            case 126:
            case 127:
            case 128:
            case 129:
            case 130:
            case 131:
            case 132:
            case 133:
            case 134:
            case 135:
            case 136:
            case 137:
            case 138:
            case 139:
            case 140:
            case 141:
            case 142:
            case 143:
            case 144:
            case 145:
            case 146:
            case 147:
            case 148:
            case 149:
            case 150:
            case 151:
            case 152:
            case 153:
            case 154:
            case 155:
            case 156:
            case 161:
            case 188:
            default:
                break;
            case 157:
                this.selectedOverworldGeneratorOptions.dungeonChance = (int)d;
                break;
            case 158:
                this.selectedOverworldGeneratorOptions.waterLakeChance = (int)d;
                break;
            case 159:
                this.selectedOverworldGeneratorOptions.lavaLakeChance = (int)d;
                break;
            case 160:
                this.selectedOverworldGeneratorOptions.seaLevel = (int)d;
                break;
            case 162:
                this.selectedOverworldGeneratorOptions.fixedBiome = (int)d;
                break;
            case 163:
                this.selectedOverworldGeneratorOptions.biomeSize = (int)d;
                break;
            case 164:
                this.selectedOverworldGeneratorOptions.riverSize = (int)d;
                break;
            case 165:
                this.selectedOverworldGeneratorOptions.dirtSize = (int)d;
                break;
            case 166:
                this.selectedOverworldGeneratorOptions.dirtCount = (int)d;
                break;
            case 167:
                this.selectedOverworldGeneratorOptions.dirtMinHeight = (int)d;
                break;
            case 168:
                this.selectedOverworldGeneratorOptions.dirtMaxHeight = (int)d;
                break;
            case 169:
                this.selectedOverworldGeneratorOptions.gravelSize = (int)d;
                break;
            case 170:
                this.selectedOverworldGeneratorOptions.gravelCount = (int)d;
                break;
            case 171:
                this.selectedOverworldGeneratorOptions.gravelMinHeight = (int)d;
                break;
            case 172:
                this.selectedOverworldGeneratorOptions.gravelMaxHeight = (int)d;
                break;
            case 173:
                this.selectedOverworldGeneratorOptions.graniteSize = (int)d;
                break;
            case 174:
                this.selectedOverworldGeneratorOptions.graniteCount = (int)d;
                break;
            case 175:
                this.selectedOverworldGeneratorOptions.graniteMinHeight = (int)d;
                break;
            case 176:
                this.selectedOverworldGeneratorOptions.graniteMaxHeight = (int)d;
                break;
            case 177:
                this.selectedOverworldGeneratorOptions.dioriteSize = (int)d;
                break;
            case 178:
                this.selectedOverworldGeneratorOptions.dioriteCount = (int)d;
                break;
            case 179:
                this.selectedOverworldGeneratorOptions.dioriteMinHeight = (int)d;
                break;
            case 180:
                this.selectedOverworldGeneratorOptions.dioriteMaxHeight = (int)d;
                break;
            case 181:
                this.selectedOverworldGeneratorOptions.andesiteSize = (int)d;
                break;
            case 182:
                this.selectedOverworldGeneratorOptions.andesiteCount = (int)d;
                break;
            case 183:
                this.selectedOverworldGeneratorOptions.andesiteMinHeight = (int)d;
                break;
            case 184:
                this.selectedOverworldGeneratorOptions.andesiteMaxHeight = (int)d;
                break;
            case 185:
                this.selectedOverworldGeneratorOptions.coalSize = (int)d;
                break;
            case 186:
                this.selectedOverworldGeneratorOptions.coalCount = (int)d;
                break;
            case 187:
                this.selectedOverworldGeneratorOptions.coalMinHeight = (int)d;
                break;
            case 189:
                this.selectedOverworldGeneratorOptions.coalMaxHeight = (int)d;
                break;
            case 190:
                this.selectedOverworldGeneratorOptions.ironSize = (int)d;
                break;
            case 191:
                this.selectedOverworldGeneratorOptions.ironCount = (int)d;
                break;
            case 192:
                this.selectedOverworldGeneratorOptions.ironMinHeight = (int)d;
                break;
            case 193:
                this.selectedOverworldGeneratorOptions.ironMaxHeight = (int)d;
                break;
            case 194:
                this.selectedOverworldGeneratorOptions.goldSize = (int)d;
                break;
            case 195:
                this.selectedOverworldGeneratorOptions.goldCount = (int)d;
                break;
            case 196:
                this.selectedOverworldGeneratorOptions.goldMinHeight = (int)d;
                break;
            case 197:
                this.selectedOverworldGeneratorOptions.goldMaxHeight = (int)d;
                break;
            case 198:
                this.selectedOverworldGeneratorOptions.redstoneSize = (int)d;
                break;
            case 199:
                this.selectedOverworldGeneratorOptions.redstoneCount = (int)d;
                break;
            case 200:
                this.selectedOverworldGeneratorOptions.redstoneMinHeight = (int)d;
                break;
            case 201:
                this.selectedOverworldGeneratorOptions.redstoneMaxHeight = (int)d;
                break;
            case 202:
                this.selectedOverworldGeneratorOptions.diamondSize = (int)d;
                break;
            case 203:
                this.selectedOverworldGeneratorOptions.diamondCount = (int)d;
                break;
            case 204:
                this.selectedOverworldGeneratorOptions.diamondMinHeight = (int)d;
                break;
            case 205:
                this.selectedOverworldGeneratorOptions.diamondMaxHeight = (int)d;
                break;
            case 206:
                this.selectedOverworldGeneratorOptions.lapisSize = (int)d;
                break;
            case 207:
                this.selectedOverworldGeneratorOptions.lapisCount = (int)d;
                break;
            case 208:
                this.selectedOverworldGeneratorOptions.lapisMinHeight = (int)d;
                break;
            case 209:
                this.selectedOverworldGeneratorOptions.lapisMaxHeight = (int)d;
        }

        if (i >= 100 && i < 116) {
            GuiEventListener guiEventListener = this.overworldGeneratorOptions.getElement(i - 100 + 132);
            if (guiEventListener != null) {
                ((TextFieldWidget)guiEventListener).setText(this.formatValue(i, d));
            }
        }

        if (!this.selectedOverworldGeneratorOptions.equals(this.defaultOverworldGeneratorOptions)) {
            this.updateDefaultsButton(true);
        }
    }

    private void resetOverworldGeneratorOptions() {
        this.selectedOverworldGeneratorOptions.reset();
        this.updateOverworldGeneratorOptions();
        this.updateDefaultsButton(false);
    }

    private void queueButtonClick(int i) {
        this.queuedButtonId = i;
        this.updateButtons(true);
    }

    private void toggleDefaults() {
        switch (this.queuedButtonId) {
            case 300:
                this.m_17254699();
                break;
            case 304:
                this.resetOverworldGeneratorOptions();
        }

        this.queuedButtonId = 0;
        this.skipNextClick = true;
        this.updateButtons(false);
    }

    private void updateButtons(boolean bl) {
        this.confirmYesButton.visible = bl;
        this.confirmNoButton.visible = bl;
        this.randomizeButton.active = !bl;
        this.doneButton.active = !bl;
        this.prevPageButton.active = !bl;
        this.nextPageButton.active = !bl;
        this.defaultsButton.active = this.defaultsButtonActive && !bl;
        this.presetsButton.active = !bl;
        this.overworldGeneratorOptions.m_46820690(!bl);
    }

    private void updatePageIndicators() {
        this.prevPageButton.active = this.overworldGeneratorOptions.getPage() != 0;
        this.nextPageButton.active = this.overworldGeneratorOptions.getPage() != this.overworldGeneratorOptions.getOptionCount() - 1;
        this.pageTitle = I18n.translate("book.pageIndicator", this.overworldGeneratorOptions.getPage() + 1, this.overworldGeneratorOptions.getOptionCount());
        this.pageDescription = this.pageDescriptions[this.overworldGeneratorOptions.getPage()];
        this.randomizeButton.active = this.overworldGeneratorOptions.getPage() != this.overworldGeneratorOptions.getOptionCount() - 1;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (this.queuedButtonId != 0) {
            return false;
        }

        switch (i) {
            case 264:
                this.modifyValue(-1.0F);
                return true;
            case 265:
                this.modifyValue(1.0F);
                return true;
            default:
                return super.keyPressed(i, j, k);
        }
    }

    private void modifyValue(float f) {
        GuiEventListener guiEventListener = this.overworldGeneratorOptions.getSelected();
        if (guiEventListener instanceof TextFieldWidget) {
            float g = f;
            if (Screen.isShiftDown()) {
                g *= 0.1F;
                if (Screen.isControlDown()) {
                    g *= 0.1F;
                }
            } else if (Screen.isControlDown()) {
                g *= 10.0F;
                if (Screen.isAltDown()) {
                    g *= 10.0F;
                }
            }

            TextFieldWidget textFieldWidget = (TextFieldWidget)guiEventListener;
            Float float_ = Floats.tryParse(textFieldWidget.getText());
            if (float_ != null) {
                float_ = float_ + g;
                int i = textFieldWidget.getId();
                String string = this.formatValue(textFieldWidget.getId(), float_.floatValue());
                textFieldWidget.setText(string);
                this.setValue(i, string);
            }
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (super.mouseClicked(d, e, i)) {
            return true;
        } else {
            return this.queuedButtonId == 0 && !this.skipNextClick ? this.overworldGeneratorOptions.mouseClicked(d, e, i) : false;
        }
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        if (super.mouseReleased(d, e, i)) {
            return true;
        } else if (this.skipNextClick) {
            this.skipNextClick = false;
            return false;
        } else {
            return this.queuedButtonId != 0 ? false : this.overworldGeneratorOptions.mouseReleased(d, e, i);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.overworldGeneratorOptions.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 2, 16777215);
        this.drawCenteredString(this.textRenderer, this.pageTitle, this.width / 2, 12, 16777215);
        this.drawCenteredString(this.textRenderer, this.pageDescription, this.width / 2, 22, 16777215);
        super.render(i, j, f);
        if (this.queuedButtonId != 0) {
            fill(0, 0, this.width, this.height, Integer.MIN_VALUE);
            this.drawHorizontalLine(this.width / 2 - 91, this.width / 2 + 90, 99, -2039584);
            this.drawHorizontalLine(this.width / 2 - 91, this.width / 2 + 90, 185, -6250336);
            this.drawVerticalLine(this.width / 2 - 91, 99, 185, -2039584);
            this.drawVerticalLine(this.width / 2 + 90, 99, 185, -6250336);
            float g = 85.0F;
            float h = 180.0F;
            GlStateManager.disableLighting();
            GlStateManager.disableFog();
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            float k = 32.0F;
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(this.width / 2 - 90, 185.0, 0.0).texture(0.0, 2.65625).color(64, 64, 64, 64).nextVertex();
            bufferBuilder.vertex(this.width / 2 + 90, 185.0, 0.0).texture(5.625, 2.65625).color(64, 64, 64, 64).nextVertex();
            bufferBuilder.vertex(this.width / 2 + 90, 100.0, 0.0).texture(5.625, 0.0).color(64, 64, 64, 64).nextVertex();
            bufferBuilder.vertex(this.width / 2 - 90, 100.0, 0.0).texture(0.0, 0.0).color(64, 64, 64, 64).nextVertex();
            tesselator.end();
            this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.custom.confirmTitle"), this.width / 2, 105, 16777215);
            this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.custom.confirm1"), this.width / 2, 125, 16777215);
            this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.custom.confirm2"), this.width / 2, 135, 16777215);
            this.confirmYesButton.render(i, j, f);
            this.confirmNoButton.render(i, j, f);
        }
    }
}

