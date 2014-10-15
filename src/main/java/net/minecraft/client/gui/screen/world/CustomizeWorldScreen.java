package net.minecraft.client.gui.screen.world;

import com.google.common.base.Predicate;
import com.google.common.primitives.Floats;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions__Builder;

@Environment(EnvType.CLIENT)
public class CustomizeWorldScreen extends Screen implements GeneratorOptionSlider__ValueFormatter, OverworldGeneratorOptionsWidget__Controller {
    private CreateWorldScreen parentScreen;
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
    private boolean defaultsButtonActive = false;
    private int queuedButtonId = 0;
    private boolean skipNextClick = false;
    private Predicate floatValidator = new CustomizeWorldScreen__31182183(this);
    private OverworldGeneratorOptions__Builder defaultOverworldGeneratorOptions = new OverworldGeneratorOptions__Builder();
    private OverworldGeneratorOptions__Builder selectedOverworldGeneratorOptions;
    private Random random = new Random();

    public CustomizeWorldScreen(Screen var1, String var2) {
        this.parentScreen = (CreateWorldScreen)var1;
        this.selectOverworldGeneratorOptions(var2);
    }

    @Override
    public void init() {
        int var1 = 0;
        int var2 = 0;
        if (this.overworldGeneratorOptions != null) {
            var1 = this.overworldGeneratorOptions.getPage();
            var2 = this.overworldGeneratorOptions.getScrollAmount();
        }

        this.title = I18n.translate("options.customizeTitle");
        this.buttons.clear();
        this.buttons.add(this.prevPageButton = new ButtonWidget(302, 20, 5, 80, 20, I18n.translate("createWorld.customize.custom.prev")));
        this.buttons.add(this.nextPageButton = new ButtonWidget(303, this.width - 100, 5, 80, 20, I18n.translate("createWorld.customize.custom.next")));
        this.buttons
            .add(
                this.defaultsButton = new ButtonWidget(
                    304, this.width / 2 - 187, this.height - 27, 90, 20, I18n.translate("createWorld.customize.custom.defaults")
                )
            );
        this.buttons
            .add(
                this.randomizeButton = new ButtonWidget(
                    301, this.width / 2 - 92, this.height - 27, 90, 20, I18n.translate("createWorld.customize.custom.randomize")
                )
            );
        this.buttons
            .add(
                this.presetsButton = new ButtonWidget(305, this.width / 2 + 3, this.height - 27, 90, 20, I18n.translate("createWorld.customize.custom.presets"))
            );
        this.buttons.add(this.doneButton = new ButtonWidget(300, this.width / 2 + 98, this.height - 27, 90, 20, I18n.translate("gui.done")));
        this.defaultsButton.active = this.defaultsButtonActive;
        this.confirmYesButton = new ButtonWidget(306, this.width / 2 - 55, 160, 50, 20, I18n.translate("gui.yes"));
        this.confirmYesButton.visible = false;
        this.buttons.add(this.confirmYesButton);
        this.confirmNoButton = new ButtonWidget(307, this.width / 2 + 5, 160, 50, 20, I18n.translate("gui.no"));
        this.confirmNoButton.visible = false;
        this.buttons.add(this.confirmNoButton);
        if (this.queuedButtonId != 0) {
            this.confirmYesButton.visible = true;
            this.confirmNoButton.visible = true;
        }

        this.updateOverworldGeneratorOptions();
        if (var1 != 0) {
            this.overworldGeneratorOptions.selectPage(var1);
            this.overworldGeneratorOptions.scroll(var2);
            this.updatePageIndicators();
        }
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.overworldGeneratorOptions.handleMouse();
    }

    private void updateOverworldGeneratorOptions() {
        OverworldGeneratorOptionsWidget__GeneratorOption[] var1 = new OverworldGeneratorOptionsWidget__GeneratorOption[]{
            new OverworldGeneratorOptionsWidget__NumberOption(
                160, I18n.translate("createWorld.customize.custom.seaLevel"), true, this, 1.0F, 255.0F, this.selectedOverworldGeneratorOptions.seaLevel
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                148, I18n.translate("createWorld.customize.custom.useCaves"), true, this.selectedOverworldGeneratorOptions.useCaves
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                150, I18n.translate("createWorld.customize.custom.useStrongholds"), true, this.selectedOverworldGeneratorOptions.useStrongholds
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                151, I18n.translate("createWorld.customize.custom.useVillages"), true, this.selectedOverworldGeneratorOptions.useVillages
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                152, I18n.translate("createWorld.customize.custom.useMineShafts"), true, this.selectedOverworldGeneratorOptions.useMineshafts
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                153, I18n.translate("createWorld.customize.custom.useTemples"), true, this.selectedOverworldGeneratorOptions.useTemples
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                210, I18n.translate("createWorld.customize.custom.useMonuments"), true, this.selectedOverworldGeneratorOptions.useMonuments
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                154, I18n.translate("createWorld.customize.custom.useRavines"), true, this.selectedOverworldGeneratorOptions.useRavines
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                149, I18n.translate("createWorld.customize.custom.useDungeons"), true, this.selectedOverworldGeneratorOptions.useDungeons
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                157,
                I18n.translate("createWorld.customize.custom.dungeonChance"),
                true,
                this,
                1.0F,
                100.0F,
                this.selectedOverworldGeneratorOptions.dungeonChance
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                155, I18n.translate("createWorld.customize.custom.useWaterLakes"), true, this.selectedOverworldGeneratorOptions.useWaterLakes
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                158,
                I18n.translate("createWorld.customize.custom.waterLakeChance"),
                true,
                this,
                1.0F,
                100.0F,
                this.selectedOverworldGeneratorOptions.waterLakeChance
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                156, I18n.translate("createWorld.customize.custom.useLavaLakes"), true, this.selectedOverworldGeneratorOptions.useLavaLakes
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                159,
                I18n.translate("createWorld.customize.custom.lavaLakeChance"),
                true,
                this,
                10.0F,
                100.0F,
                this.selectedOverworldGeneratorOptions.lavaLakeChance
            ),
            new OverworldGeneratorOptionsWidget__ToggleOption(
                161, I18n.translate("createWorld.customize.custom.useLavaOceans"), true, this.selectedOverworldGeneratorOptions.useLavaOceans
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                162, I18n.translate("createWorld.customize.custom.fixedBiome"), true, this, -1.0F, 37.0F, this.selectedOverworldGeneratorOptions.fixedBiome
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                163, I18n.translate("createWorld.customize.custom.biomeSize"), true, this, 1.0F, 8.0F, this.selectedOverworldGeneratorOptions.biomeSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                164, I18n.translate("createWorld.customize.custom.riverSize"), true, this, 1.0F, 5.0F, this.selectedOverworldGeneratorOptions.riverSize
            )
        };
        OverworldGeneratorOptionsWidget__GeneratorOption[] var2 = new OverworldGeneratorOptionsWidget__GeneratorOption[]{
            new OverworldGeneratorOptionsWidget__Label(416, I18n.translate("tile.dirt.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                165, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.dirtSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                166, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.dirtCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                167, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.dirtMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                168, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.dirtMaxHeight
            ),
            new OverworldGeneratorOptionsWidget__Label(417, I18n.translate("tile.gravel.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                169, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.gravelSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                170, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.gravelCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                171,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.gravelMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                172,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.gravelMaxHeight
            ),
            new OverworldGeneratorOptionsWidget__Label(418, I18n.translate("tile.stone.granite.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                173, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.graniteSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                174, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.graniteCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                175,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.graniteMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                176,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.graniteMaxHeight
            ),
            new OverworldGeneratorOptionsWidget__Label(419, I18n.translate("tile.stone.diorite.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                177, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.dioriteSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                178, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.dioriteCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                179,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.dioriteMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                180,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.dioriteMaxHeight
            ),
            new OverworldGeneratorOptionsWidget__Label(420, I18n.translate("tile.stone.andesite.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                181, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.andesiteSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                182, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.andesiteCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                183,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.andesiteMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                184,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.andesiteMaxHeight
            ),
            new OverworldGeneratorOptionsWidget__Label(421, I18n.translate("tile.oreCoal.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                185, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.coalSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                186, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.coalCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                187, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.coalMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                189, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.coalMaxHeight
            ),
            new OverworldGeneratorOptionsWidget__Label(422, I18n.translate("tile.oreIron.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                190, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.ironSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                191, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.ironCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                192, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.ironMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                193, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.ironMaxHeight
            ),
            new OverworldGeneratorOptionsWidget__Label(423, I18n.translate("tile.oreGold.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                194, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.goldSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                195, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.goldCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                196, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.goldMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                197, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.goldMaxHeight
            ),
            new OverworldGeneratorOptionsWidget__Label(424, I18n.translate("tile.oreRedstone.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                198, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.redstoneSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                199, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.redstoneCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                200,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.redstoneMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                201,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.redstoneMaxHeight
            ),
            new OverworldGeneratorOptionsWidget__Label(425, I18n.translate("tile.oreDiamond.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                202, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.diamondSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                203, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.diamondCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                204,
                I18n.translate("createWorld.customize.custom.minHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.diamondMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                205,
                I18n.translate("createWorld.customize.custom.maxHeight"),
                false,
                this,
                0.0F,
                255.0F,
                this.selectedOverworldGeneratorOptions.diamondMaxHeight
            ),
            new OverworldGeneratorOptionsWidget__Label(426, I18n.translate("tile.oreLapis.name"), false),
            null,
            new OverworldGeneratorOptionsWidget__NumberOption(
                206, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.selectedOverworldGeneratorOptions.lapisSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                207, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.selectedOverworldGeneratorOptions.lapisCount
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                208, I18n.translate("createWorld.customize.custom.center"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.lapisMinHeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                209, I18n.translate("createWorld.customize.custom.spread"), false, this, 0.0F, 255.0F, this.selectedOverworldGeneratorOptions.lapisMaxHeight
            )
        };
        OverworldGeneratorOptionsWidget__GeneratorOption[] var3 = new OverworldGeneratorOptionsWidget__GeneratorOption[]{
            new OverworldGeneratorOptionsWidget__NumberOption(
                100,
                I18n.translate("createWorld.customize.custom.mainNoiseScaleX"),
                false,
                this,
                1.0F,
                5000.0F,
                this.selectedOverworldGeneratorOptions.mainNoiseScaleX
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                101,
                I18n.translate("createWorld.customize.custom.mainNoiseScaleY"),
                false,
                this,
                1.0F,
                5000.0F,
                this.selectedOverworldGeneratorOptions.mainNoiseScaleY
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                102,
                I18n.translate("createWorld.customize.custom.mainNoiseScaleZ"),
                false,
                this,
                1.0F,
                5000.0F,
                this.selectedOverworldGeneratorOptions.mainNoiseScaleZ
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                103,
                I18n.translate("createWorld.customize.custom.depthNoiseScaleX"),
                false,
                this,
                1.0F,
                2000.0F,
                this.selectedOverworldGeneratorOptions.depthNoisescaleX
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                104,
                I18n.translate("createWorld.customize.custom.depthNoiseScaleZ"),
                false,
                this,
                1.0F,
                2000.0F,
                this.selectedOverworldGeneratorOptions.depthNoiseScaleZ
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                105,
                I18n.translate("createWorld.customize.custom.depthNoiseScaleExponent"),
                false,
                this,
                0.01F,
                20.0F,
                this.selectedOverworldGeneratorOptions.depthNoiseScaleExponent
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                106, I18n.translate("createWorld.customize.custom.baseSize"), false, this, 1.0F, 25.0F, this.selectedOverworldGeneratorOptions.baseSize
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                107,
                I18n.translate("createWorld.customize.custom.coordinateScale"),
                false,
                this,
                1.0F,
                6000.0F,
                this.selectedOverworldGeneratorOptions.coordinateScale
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                108, I18n.translate("createWorld.customize.custom.heightScale"), false, this, 1.0F, 6000.0F, this.selectedOverworldGeneratorOptions.heightScale
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                109, I18n.translate("createWorld.customize.custom.stretchY"), false, this, 0.01F, 50.0F, this.selectedOverworldGeneratorOptions.stretchY
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                110,
                I18n.translate("createWorld.customize.custom.upperLimitScale"),
                false,
                this,
                1.0F,
                5000.0F,
                this.selectedOverworldGeneratorOptions.upperLimitScale
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                111,
                I18n.translate("createWorld.customize.custom.lowerLimitScale"),
                false,
                this,
                1.0F,
                5000.0F,
                this.selectedOverworldGeneratorOptions.lowerLimitScale
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                112,
                I18n.translate("createWorld.customize.custom.biomeDepthWeight"),
                false,
                this,
                1.0F,
                20.0F,
                this.selectedOverworldGeneratorOptions.biomeDepthWeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                113,
                I18n.translate("createWorld.customize.custom.biomeDepthOffset"),
                false,
                this,
                0.0F,
                20.0F,
                this.selectedOverworldGeneratorOptions.biomeDepthOffset
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                114,
                I18n.translate("createWorld.customize.custom.biomeScaleWeight"),
                false,
                this,
                1.0F,
                20.0F,
                this.selectedOverworldGeneratorOptions.biomeScaleWeight
            ),
            new OverworldGeneratorOptionsWidget__NumberOption(
                115,
                I18n.translate("createWorld.customize.custom.biomeScaleOffset"),
                false,
                this,
                0.0F,
                20.0F,
                this.selectedOverworldGeneratorOptions.biomeScaleOffset
            )
        };
        OverworldGeneratorOptionsWidget__GeneratorOption[] var4 = new OverworldGeneratorOptionsWidget__GeneratorOption[]{
            new OverworldGeneratorOptionsWidget__Label(400, I18n.translate("createWorld.customize.custom.mainNoiseScaleX") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                132, String.format("%5.3f", this.selectedOverworldGeneratorOptions.mainNoiseScaleX), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(401, I18n.translate("createWorld.customize.custom.mainNoiseScaleY") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                133, String.format("%5.3f", this.selectedOverworldGeneratorOptions.mainNoiseScaleY), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(402, I18n.translate("createWorld.customize.custom.mainNoiseScaleZ") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                134, String.format("%5.3f", this.selectedOverworldGeneratorOptions.mainNoiseScaleZ), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(403, I18n.translate("createWorld.customize.custom.depthNoiseScaleX") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                135, String.format("%5.3f", this.selectedOverworldGeneratorOptions.depthNoisescaleX), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(404, I18n.translate("createWorld.customize.custom.depthNoiseScaleZ") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                136, String.format("%5.3f", this.selectedOverworldGeneratorOptions.depthNoiseScaleZ), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(405, I18n.translate("createWorld.customize.custom.depthNoiseScaleExponent") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                137, String.format("%2.3f", this.selectedOverworldGeneratorOptions.depthNoiseScaleExponent), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(406, I18n.translate("createWorld.customize.custom.baseSize") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                138, String.format("%2.3f", this.selectedOverworldGeneratorOptions.baseSize), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(407, I18n.translate("createWorld.customize.custom.coordinateScale") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                139, String.format("%5.3f", this.selectedOverworldGeneratorOptions.coordinateScale), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(408, I18n.translate("createWorld.customize.custom.heightScale") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                140, String.format("%5.3f", this.selectedOverworldGeneratorOptions.heightScale), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(409, I18n.translate("createWorld.customize.custom.stretchY") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                141, String.format("%2.3f", this.selectedOverworldGeneratorOptions.stretchY), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(410, I18n.translate("createWorld.customize.custom.upperLimitScale") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                142, String.format("%5.3f", this.selectedOverworldGeneratorOptions.upperLimitScale), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(411, I18n.translate("createWorld.customize.custom.lowerLimitScale") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                143, String.format("%5.3f", this.selectedOverworldGeneratorOptions.lowerLimitScale), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(412, I18n.translate("createWorld.customize.custom.biomeDepthWeight") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                144, String.format("%2.3f", this.selectedOverworldGeneratorOptions.biomeDepthWeight), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(413, I18n.translate("createWorld.customize.custom.biomeDepthOffset") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                145, String.format("%2.3f", this.selectedOverworldGeneratorOptions.biomeDepthOffset), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(414, I18n.translate("createWorld.customize.custom.biomeScaleWeight") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                146, String.format("%2.3f", this.selectedOverworldGeneratorOptions.biomeScaleWeight), false, this.floatValidator
            ),
            new OverworldGeneratorOptionsWidget__Label(415, I18n.translate("createWorld.customize.custom.biomeScaleOffset") + ":", false),
            new OverworldGeneratorOptionsWidget__TextOption(
                147, String.format("%2.3f", this.selectedOverworldGeneratorOptions.biomeScaleOffset), false, this.floatValidator
            )
        };
        this.overworldGeneratorOptions = new OverworldGeneratorOptionsWidget(
            this.minecraft, this.width, this.height, 32, this.height - 32, 25, this, var1, var2, var3, var4
        );

        for (int var5 = 0; var5 < 4; var5++) {
            this.pageDescriptions[var5] = I18n.translate("createWorld.customize.custom.page" + var5);
        }

        this.updatePageIndicators();
    }

    public String getOverworldGeneratorOptions() {
        return this.selectedOverworldGeneratorOptions.toString().replace("\n", "");
    }

    public void selectOverworldGeneratorOptions(String var1) {
        if (var1 != null && var1.length() != 0) {
            this.selectedOverworldGeneratorOptions = OverworldGeneratorOptions__Builder.fromJson(var1);
        } else {
            this.selectedOverworldGeneratorOptions = new OverworldGeneratorOptions__Builder();
        }
    }

    @Override
    public void setValue(int var1, String var2) {
        float var3 = 0.0F;

        try {
            var3 = Float.parseFloat(var2);
        } catch (NumberFormatException var5) {
        }

        float var4 = 0.0F;
        switch (var1) {
            case 132:
                var4 = this.selectedOverworldGeneratorOptions.mainNoiseScaleX = MathHelper.clamp(var3, 1.0F, 5000.0F);
                break;
            case 133:
                var4 = this.selectedOverworldGeneratorOptions.mainNoiseScaleY = MathHelper.clamp(var3, 1.0F, 5000.0F);
                break;
            case 134:
                var4 = this.selectedOverworldGeneratorOptions.mainNoiseScaleZ = MathHelper.clamp(var3, 1.0F, 5000.0F);
                break;
            case 135:
                var4 = this.selectedOverworldGeneratorOptions.depthNoisescaleX = MathHelper.clamp(var3, 1.0F, 2000.0F);
                break;
            case 136:
                var4 = this.selectedOverworldGeneratorOptions.depthNoiseScaleZ = MathHelper.clamp(var3, 1.0F, 2000.0F);
                break;
            case 137:
                var4 = this.selectedOverworldGeneratorOptions.depthNoiseScaleExponent = MathHelper.clamp(var3, 0.01F, 20.0F);
                break;
            case 138:
                var4 = this.selectedOverworldGeneratorOptions.baseSize = MathHelper.clamp(var3, 1.0F, 25.0F);
                break;
            case 139:
                var4 = this.selectedOverworldGeneratorOptions.coordinateScale = MathHelper.clamp(var3, 1.0F, 6000.0F);
                break;
            case 140:
                var4 = this.selectedOverworldGeneratorOptions.heightScale = MathHelper.clamp(var3, 1.0F, 6000.0F);
                break;
            case 141:
                var4 = this.selectedOverworldGeneratorOptions.stretchY = MathHelper.clamp(var3, 0.01F, 50.0F);
                break;
            case 142:
                var4 = this.selectedOverworldGeneratorOptions.upperLimitScale = MathHelper.clamp(var3, 1.0F, 5000.0F);
                break;
            case 143:
                var4 = this.selectedOverworldGeneratorOptions.lowerLimitScale = MathHelper.clamp(var3, 1.0F, 5000.0F);
                break;
            case 144:
                var4 = this.selectedOverworldGeneratorOptions.biomeDepthWeight = MathHelper.clamp(var3, 1.0F, 20.0F);
                break;
            case 145:
                var4 = this.selectedOverworldGeneratorOptions.biomeDepthOffset = MathHelper.clamp(var3, 0.0F, 20.0F);
                break;
            case 146:
                var4 = this.selectedOverworldGeneratorOptions.biomeScaleWeight = MathHelper.clamp(var3, 1.0F, 20.0F);
                break;
            case 147:
                var4 = this.selectedOverworldGeneratorOptions.biomeScaleOffset = MathHelper.clamp(var3, 0.0F, 20.0F);
        }

        if (var4 != var3 && var3 != 0.0F) {
            ((TextFieldWidget)this.overworldGeneratorOptions.getElement(var1)).setText(this.formatValue(var1, var4));
        }

        ((GeneratorOptionSlider)this.overworldGeneratorOptions.getElement(var1 - 132 + 100)).setValue(var4, false);
        if (!this.selectedOverworldGeneratorOptions.equals(this.defaultOverworldGeneratorOptions)) {
            this.updateDefaultsButton(true);
        }
    }

    private void updateDefaultsButton(boolean var1) {
        this.defaultsButtonActive = var1;
        this.defaultsButton.active = var1;
    }

    @Override
    public String formatValue(int var1, String var2, float var3) {
        return var2 + ": " + this.formatValue(var1, var3);
    }

    private String formatValue(int var1, float var2) {
        switch (var1) {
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
                return String.format("%5.3f", var2);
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
                return String.format("%2.3f", var2);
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
                return String.format("%d", (int)var2);
            case 162:
                if (var2 < 0.0F) {
                    return I18n.translate("gui.all");
                } else if ((int)var2 >= Biome.HELL.id) {
                    Biome var4 = Biome.getAll()[(int)var2 + 2];
                    return var4 != null ? var4.name : "?";
                } else {
                    Biome var3 = Biome.getAll()[(int)var2];
                    return var3 != null ? var3.name : "?";
                }
        }
    }

    @Override
    public void setValue(int var1, boolean var2) {
        switch (var1) {
            case 148:
                this.selectedOverworldGeneratorOptions.useCaves = var2;
                break;
            case 149:
                this.selectedOverworldGeneratorOptions.useDungeons = var2;
                break;
            case 150:
                this.selectedOverworldGeneratorOptions.useStrongholds = var2;
                break;
            case 151:
                this.selectedOverworldGeneratorOptions.useVillages = var2;
                break;
            case 152:
                this.selectedOverworldGeneratorOptions.useMineshafts = var2;
                break;
            case 153:
                this.selectedOverworldGeneratorOptions.useTemples = var2;
                break;
            case 154:
                this.selectedOverworldGeneratorOptions.useRavines = var2;
                break;
            case 155:
                this.selectedOverworldGeneratorOptions.useWaterLakes = var2;
                break;
            case 156:
                this.selectedOverworldGeneratorOptions.useLavaLakes = var2;
                break;
            case 161:
                this.selectedOverworldGeneratorOptions.useLavaOceans = var2;
                break;
            case 210:
                this.selectedOverworldGeneratorOptions.useMonuments = var2;
        }

        if (!this.selectedOverworldGeneratorOptions.equals(this.defaultOverworldGeneratorOptions)) {
            this.updateDefaultsButton(true);
        }
    }

    @Override
    public void setValue(int var1, float var2) {
        switch (var1) {
            case 100:
                this.selectedOverworldGeneratorOptions.mainNoiseScaleX = var2;
                break;
            case 101:
                this.selectedOverworldGeneratorOptions.mainNoiseScaleY = var2;
                break;
            case 102:
                this.selectedOverworldGeneratorOptions.mainNoiseScaleZ = var2;
                break;
            case 103:
                this.selectedOverworldGeneratorOptions.depthNoisescaleX = var2;
                break;
            case 104:
                this.selectedOverworldGeneratorOptions.depthNoiseScaleZ = var2;
                break;
            case 105:
                this.selectedOverworldGeneratorOptions.depthNoiseScaleExponent = var2;
                break;
            case 106:
                this.selectedOverworldGeneratorOptions.baseSize = var2;
                break;
            case 107:
                this.selectedOverworldGeneratorOptions.coordinateScale = var2;
                break;
            case 108:
                this.selectedOverworldGeneratorOptions.heightScale = var2;
                break;
            case 109:
                this.selectedOverworldGeneratorOptions.stretchY = var2;
                break;
            case 110:
                this.selectedOverworldGeneratorOptions.upperLimitScale = var2;
                break;
            case 111:
                this.selectedOverworldGeneratorOptions.lowerLimitScale = var2;
                break;
            case 112:
                this.selectedOverworldGeneratorOptions.biomeDepthWeight = var2;
                break;
            case 113:
                this.selectedOverworldGeneratorOptions.biomeDepthOffset = var2;
                break;
            case 114:
                this.selectedOverworldGeneratorOptions.biomeScaleWeight = var2;
                break;
            case 115:
                this.selectedOverworldGeneratorOptions.biomeScaleOffset = var2;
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
                this.selectedOverworldGeneratorOptions.dungeonChance = (int)var2;
                break;
            case 158:
                this.selectedOverworldGeneratorOptions.waterLakeChance = (int)var2;
                break;
            case 159:
                this.selectedOverworldGeneratorOptions.lavaLakeChance = (int)var2;
                break;
            case 160:
                this.selectedOverworldGeneratorOptions.seaLevel = (int)var2;
                break;
            case 162:
                this.selectedOverworldGeneratorOptions.fixedBiome = (int)var2;
                break;
            case 163:
                this.selectedOverworldGeneratorOptions.biomeSize = (int)var2;
                break;
            case 164:
                this.selectedOverworldGeneratorOptions.riverSize = (int)var2;
                break;
            case 165:
                this.selectedOverworldGeneratorOptions.dirtSize = (int)var2;
                break;
            case 166:
                this.selectedOverworldGeneratorOptions.dirtCount = (int)var2;
                break;
            case 167:
                this.selectedOverworldGeneratorOptions.dirtMinHeight = (int)var2;
                break;
            case 168:
                this.selectedOverworldGeneratorOptions.dirtMaxHeight = (int)var2;
                break;
            case 169:
                this.selectedOverworldGeneratorOptions.gravelSize = (int)var2;
                break;
            case 170:
                this.selectedOverworldGeneratorOptions.gravelCount = (int)var2;
                break;
            case 171:
                this.selectedOverworldGeneratorOptions.gravelMinHeight = (int)var2;
                break;
            case 172:
                this.selectedOverworldGeneratorOptions.gravelMaxHeight = (int)var2;
                break;
            case 173:
                this.selectedOverworldGeneratorOptions.graniteSize = (int)var2;
                break;
            case 174:
                this.selectedOverworldGeneratorOptions.graniteCount = (int)var2;
                break;
            case 175:
                this.selectedOverworldGeneratorOptions.graniteMinHeight = (int)var2;
                break;
            case 176:
                this.selectedOverworldGeneratorOptions.graniteMaxHeight = (int)var2;
                break;
            case 177:
                this.selectedOverworldGeneratorOptions.dioriteSize = (int)var2;
                break;
            case 178:
                this.selectedOverworldGeneratorOptions.dioriteCount = (int)var2;
                break;
            case 179:
                this.selectedOverworldGeneratorOptions.dioriteMinHeight = (int)var2;
                break;
            case 180:
                this.selectedOverworldGeneratorOptions.dioriteMaxHeight = (int)var2;
                break;
            case 181:
                this.selectedOverworldGeneratorOptions.andesiteSize = (int)var2;
                break;
            case 182:
                this.selectedOverworldGeneratorOptions.andesiteCount = (int)var2;
                break;
            case 183:
                this.selectedOverworldGeneratorOptions.andesiteMinHeight = (int)var2;
                break;
            case 184:
                this.selectedOverworldGeneratorOptions.andesiteMaxHeight = (int)var2;
                break;
            case 185:
                this.selectedOverworldGeneratorOptions.coalSize = (int)var2;
                break;
            case 186:
                this.selectedOverworldGeneratorOptions.coalCount = (int)var2;
                break;
            case 187:
                this.selectedOverworldGeneratorOptions.coalMinHeight = (int)var2;
                break;
            case 189:
                this.selectedOverworldGeneratorOptions.coalMaxHeight = (int)var2;
                break;
            case 190:
                this.selectedOverworldGeneratorOptions.ironSize = (int)var2;
                break;
            case 191:
                this.selectedOverworldGeneratorOptions.ironCount = (int)var2;
                break;
            case 192:
                this.selectedOverworldGeneratorOptions.ironMinHeight = (int)var2;
                break;
            case 193:
                this.selectedOverworldGeneratorOptions.ironMaxHeight = (int)var2;
                break;
            case 194:
                this.selectedOverworldGeneratorOptions.goldSize = (int)var2;
                break;
            case 195:
                this.selectedOverworldGeneratorOptions.goldCount = (int)var2;
                break;
            case 196:
                this.selectedOverworldGeneratorOptions.goldMinHeight = (int)var2;
                break;
            case 197:
                this.selectedOverworldGeneratorOptions.goldMaxHeight = (int)var2;
                break;
            case 198:
                this.selectedOverworldGeneratorOptions.redstoneSize = (int)var2;
                break;
            case 199:
                this.selectedOverworldGeneratorOptions.redstoneCount = (int)var2;
                break;
            case 200:
                this.selectedOverworldGeneratorOptions.redstoneMinHeight = (int)var2;
                break;
            case 201:
                this.selectedOverworldGeneratorOptions.redstoneMaxHeight = (int)var2;
                break;
            case 202:
                this.selectedOverworldGeneratorOptions.diamondSize = (int)var2;
                break;
            case 203:
                this.selectedOverworldGeneratorOptions.diamondCount = (int)var2;
                break;
            case 204:
                this.selectedOverworldGeneratorOptions.diamondMinHeight = (int)var2;
                break;
            case 205:
                this.selectedOverworldGeneratorOptions.diamondMaxHeight = (int)var2;
                break;
            case 206:
                this.selectedOverworldGeneratorOptions.lapisSize = (int)var2;
                break;
            case 207:
                this.selectedOverworldGeneratorOptions.lapisCount = (int)var2;
                break;
            case 208:
                this.selectedOverworldGeneratorOptions.lapisMinHeight = (int)var2;
                break;
            case 209:
                this.selectedOverworldGeneratorOptions.lapisMaxHeight = (int)var2;
        }

        if (var1 >= 100 && var1 < 116) {
            GuiElement var3 = this.overworldGeneratorOptions.getElement(var1 - 100 + 132);
            if (var3 != null) {
                ((TextFieldWidget)var3).setText(this.formatValue(var1, var2));
            }
        }

        if (!this.selectedOverworldGeneratorOptions.equals(this.defaultOverworldGeneratorOptions)) {
            this.updateDefaultsButton(true);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            switch (var1.id) {
                case 300:
                    this.parentScreen.generatorOptions = this.selectedOverworldGeneratorOptions.toString();
                    this.minecraft.openScreen(this.parentScreen);
                    break;
                case 301:
                    for (int var2 = 0; var2 < this.overworldGeneratorOptions.size(); var2++) {
                        OverworldGeneratorOptionsWidget__GeneratorOptionsEntry var3 = this.overworldGeneratorOptions.getEntry(var2);
                        GuiElement var4 = var3.getLeft();
                        if (var4 instanceof ButtonWidget) {
                            ButtonWidget var5 = (ButtonWidget)var4;
                            if (var5 instanceof GeneratorOptionSlider) {
                                float var6 = ((GeneratorOptionSlider)var5).getAmount() * (0.75F + this.random.nextFloat() * 0.5F)
                                    + (this.random.nextFloat() * 0.1F - 0.05F);
                                ((GeneratorOptionSlider)var5).setAmount(MathHelper.clamp(var6, 0.0F, 1.0F));
                            } else if (var5 instanceof GeneratorOptionToggle) {
                                ((GeneratorOptionToggle)var5).setValue(this.random.nextBoolean());
                            }
                        }

                        GuiElement var8 = var3.getRight();
                        if (var8 instanceof ButtonWidget) {
                            ButtonWidget var9 = (ButtonWidget)var8;
                            if (var9 instanceof GeneratorOptionSlider) {
                                float var7 = ((GeneratorOptionSlider)var9).getAmount() * (0.75F + this.random.nextFloat() * 0.5F)
                                    + (this.random.nextFloat() * 0.1F - 0.05F);
                                ((GeneratorOptionSlider)var9).setAmount(MathHelper.clamp(var7, 0.0F, 1.0F));
                            } else if (var9 instanceof GeneratorOptionToggle) {
                                ((GeneratorOptionToggle)var9).setValue(this.random.nextBoolean());
                            }
                        }
                    }
                    break;
                case 302:
                    this.overworldGeneratorOptions.prevPage();
                    this.updatePageIndicators();
                    break;
                case 303:
                    this.overworldGeneratorOptions.nextPage();
                    this.updatePageIndicators();
                    break;
                case 304:
                    if (this.defaultsButtonActive) {
                        this.queueButtonClick(304);
                    }
                    break;
                case 305:
                    this.minecraft.openScreen(new CustomizeWorldPresetsScreen(this));
                    break;
                case 306:
                    this.toggleDefaults();
                    break;
                case 307:
                    this.queuedButtonId = 0;
                    this.toggleDefaults();
            }
        }
    }

    private void resetOverworldGeneratorOptions() {
        this.selectedOverworldGeneratorOptions.reset();
        this.updateOverworldGeneratorOptions();
        this.updateDefaultsButton(false);
    }

    private void queueButtonClick(int var1) {
        this.queuedButtonId = var1;
        this.updateButtons(true);
    }

    private void toggleDefaults() {
        switch (this.queuedButtonId) {
            case 300:
                this.buttonClicked((GeneratorOptionToggle)this.overworldGeneratorOptions.getElement(300));
                break;
            case 304:
                this.resetOverworldGeneratorOptions();
        }

        this.queuedButtonId = 0;
        this.skipNextClick = true;
        this.updateButtons(false);
    }

    private void updateButtons(boolean var1) {
        this.confirmYesButton.visible = var1;
        this.confirmNoButton.visible = var1;
        this.randomizeButton.active = !var1;
        this.doneButton.active = !var1;
        this.prevPageButton.active = !var1;
        this.nextPageButton.active = !var1;
        this.defaultsButton.active = this.defaultsButtonActive && !var1;
        this.presetsButton.active = !var1;
        this.overworldGeneratorOptions.setActive(!var1);
    }

    private void updatePageIndicators() {
        this.prevPageButton.active = this.overworldGeneratorOptions.getPage() != 0;
        this.nextPageButton.active = this.overworldGeneratorOptions.getPage() != this.overworldGeneratorOptions.getOptionCount() - 1;
        this.pageTitle = I18n.translate("book.pageIndicator", this.overworldGeneratorOptions.getPage() + 1, this.overworldGeneratorOptions.getOptionCount());
        this.pageDescription = this.pageDescriptions[this.overworldGeneratorOptions.getPage()];
        this.randomizeButton.active = this.overworldGeneratorOptions.getPage() != this.overworldGeneratorOptions.getOptionCount() - 1;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        super.keyPressed(var1, var2);
        if (this.queuedButtonId == 0) {
            switch (var2) {
                case 200:
                    this.modifyValue(1.0F);
                    break;
                case 208:
                    this.modifyValue(-1.0F);
                    break;
                default:
                    this.overworldGeneratorOptions.keyPressed(var1, var2);
            }
        }
    }

    private void modifyValue(float var1) {
        GuiElement var2 = this.overworldGeneratorOptions.getSelected();
        if (var2 instanceof TextFieldWidget) {
            float var3 = var1;
            if (Screen.isShiftDown()) {
                var3 *= 0.1F;
                if (Screen.isControlDown()) {
                    var3 *= 0.1F;
                }
            } else if (Screen.isControlDown()) {
                var3 *= 10.0F;
                if (Screen.isAltDown()) {
                    var3 *= 10.0F;
                }
            }

            TextFieldWidget var4 = (TextFieldWidget)var2;
            Float var5 = Floats.tryParse(var4.getText());
            if (var5 != null) {
                var5 = var5 + var3;
                int var6 = var4.getId();
                String var7 = this.formatValue(var4.getId(), var5);
                var4.setText(var7);
                this.setValue(var6, var7);
            }
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        if (this.queuedButtonId == 0 && !this.skipNextClick) {
            this.overworldGeneratorOptions.mouseClicked(var1, var2, var3);
        }
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        super.mouseReleased(var1, var2, var3);
        if (this.skipNextClick) {
            this.skipNextClick = false;
        } else if (this.queuedButtonId == 0) {
            this.overworldGeneratorOptions.mouseReleased(var1, var2, var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.overworldGeneratorOptions.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 2, 16777215);
        this.drawCenteredString(this.textRenderer, this.pageTitle, this.width / 2, 12, 16777215);
        this.drawCenteredString(this.textRenderer, this.pageDescription, this.width / 2, 22, 16777215);
        super.render(var1, var2, var3);
        if (this.queuedButtonId != 0) {
            fill(0, 0, this.width, this.height, Integer.MIN_VALUE);
            this.drawHorizontalLine(this.width / 2 - 91, this.width / 2 + 90, 99, -2039584);
            this.drawHorizontalLine(this.width / 2 - 91, this.width / 2 + 90, 185, -6250336);
            this.drawVerticalLine(this.width / 2 - 91, 99, 185, -2039584);
            this.drawVerticalLine(this.width / 2 + 90, 99, 185, -6250336);
            float var4 = 85.0F;
            float var5 = 180.0F;
            GlStateManager.disableLighting();
            GlStateManager.disableFog();
            Tesselator var6 = Tesselator.getInstance();
            BufferBuilder var7 = var6.getBuffer();
            this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            float var8 = 32.0F;
            var7.begin();
            var7.color(4210752);
            var7.vertex(this.width / 2 - 90, 185.0, 0.0, 0.0, 2.65625);
            var7.vertex(this.width / 2 + 90, 185.0, 0.0, 5.625, 2.65625);
            var7.vertex(this.width / 2 + 90, 100.0, 0.0, 5.625, 0.0);
            var7.vertex(this.width / 2 - 90, 100.0, 0.0, 0.0, 0.0);
            var6.end();
            this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.custom.confirmTitle"), this.width / 2, 105, 16777215);
            this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.custom.confirm1"), this.width / 2, 125, 16777215);
            this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.custom.confirm2"), this.width / 2, 135, 16777215);
            this.confirmYesButton.render(this.minecraft, var1, var2);
            this.confirmNoButton.render(this.minecraft, var1, var2);
        }
    }
}

