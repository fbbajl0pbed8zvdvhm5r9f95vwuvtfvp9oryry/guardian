package net.minecraft.client.gui.screen;

import com.google.common.base.Predicate;
import com.google.common.primitives.Floats;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2254;
import net.minecraft.class_2296;
import net.minecraft.class_2301;
import net.minecraft.class_2302;
import net.minecraft.class_2303;
import net.minecraft.class_2304;
import net.minecraft.class_2305;
import net.minecraft.class_2306;
import net.minecraft.class_2307;
import net.minecraft.class_4740;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.PagedEntryListWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.SwitchWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
public class CustomizeWorldScreen extends Screen implements class_2296, class_2302 {
    private CreateWorldScreen parent;
    protected String title = "Customize World Settings";
    protected String page = "Page 1 of 3";
    protected String subtitle = "Basic Settings";
    protected String[] pageNames = new String[4];
    private PagedEntryListWidget settingsWidget;
    private ButtonWidget doneButton;
    private ButtonWidget randomizeButton;
    private ButtonWidget resetToDefaultsButton;
    private ButtonWidget previousButton;
    private ButtonWidget nextButton;
    private ButtonWidget yesButton;
    private ButtonWidget noButton;
    private ButtonWidget presetsButton;
    private boolean modified = false;
    private int buttonLastPushed = 0;
    private boolean cancelled = false;
    private Predicate floatVerifier = new class_4740(this);
    private class_2254 field_10436 = new class_2254();
    private class_2254 field_10437;
    private Random random = new Random();

    public CustomizeWorldScreen(Screen var1, String var2) {
        this.parent = (CreateWorldScreen)var1;
        this.loadProps(var2);
    }

    @Override
    public void init() {
        int var1 = 0;
        int var2 = 0;
        if (this.settingsWidget != null) {
            var1 = this.settingsWidget.getCurrentPageId();
            var2 = this.settingsWidget.getScrollAmount();
        }

        this.title = I18n.translate("options.customizeTitle");
        this.buttons.clear();
        this.buttons.add(this.previousButton = new ButtonWidget(302, 20, 5, 80, 20, I18n.translate("createWorld.customize.custom.prev")));
        this.buttons.add(this.nextButton = new ButtonWidget(303, this.width - 100, 5, 80, 20, I18n.translate("createWorld.customize.custom.next")));
        this.buttons
            .add(
                this.resetToDefaultsButton = new ButtonWidget(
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
        this.resetToDefaultsButton.active = this.modified;
        this.yesButton = new ButtonWidget(306, this.width / 2 - 55, 160, 50, 20, I18n.translate("gui.yes"));
        this.yesButton.visible = false;
        this.buttons.add(this.yesButton);
        this.noButton = new ButtonWidget(307, this.width / 2 + 5, 160, 50, 20, I18n.translate("gui.no"));
        this.noButton.visible = false;
        this.buttons.add(this.noButton);
        if (this.buttonLastPushed != 0) {
            this.yesButton.visible = true;
            this.noButton.visible = true;
        }

        this.initPages();
        if (var1 != 0) {
            this.settingsWidget.setCurrentPage(var1);
            this.settingsWidget.scroll(var2);
            this.initButtons();
        }
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.settingsWidget.handleMouse();
    }

    private void initPages() {
        class_2306[] var1 = new class_2306[]{
            new class_2307(160, I18n.translate("createWorld.customize.custom.seaLevel"), true, this, 1.0F, 255.0F, this.field_10437.field_10110),
            new class_2301(148, I18n.translate("createWorld.customize.custom.useCaves"), true, this.field_10437.field_10111),
            new class_2301(150, I18n.translate("createWorld.customize.custom.useStrongholds"), true, this.field_10437.field_10114),
            new class_2301(151, I18n.translate("createWorld.customize.custom.useVillages"), true, this.field_10437.field_10115),
            new class_2301(152, I18n.translate("createWorld.customize.custom.useMineShafts"), true, this.field_10437.field_10116),
            new class_2301(153, I18n.translate("createWorld.customize.custom.useTemples"), true, this.field_10437.field_10117),
            new class_2301(210, I18n.translate("createWorld.customize.custom.useMonuments"), true, this.field_10437.field_10118),
            new class_2301(154, I18n.translate("createWorld.customize.custom.useRavines"), true, this.field_10437.field_10040),
            new class_2301(149, I18n.translate("createWorld.customize.custom.useDungeons"), true, this.field_10437.field_10112),
            new class_2307(157, I18n.translate("createWorld.customize.custom.dungeonChance"), true, this, 1.0F, 100.0F, this.field_10437.field_10113),
            new class_2301(155, I18n.translate("createWorld.customize.custom.useWaterLakes"), true, this.field_10437.field_10041),
            new class_2307(158, I18n.translate("createWorld.customize.custom.waterLakeChance"), true, this, 1.0F, 100.0F, this.field_10437.field_10042),
            new class_2301(156, I18n.translate("createWorld.customize.custom.useLavaLakes"), true, this.field_10437.field_10043),
            new class_2307(159, I18n.translate("createWorld.customize.custom.lavaLakeChance"), true, this, 10.0F, 100.0F, this.field_10437.field_10044),
            new class_2301(161, I18n.translate("createWorld.customize.custom.useLavaOceans"), true, this.field_10437.field_10045),
            new class_2307(162, I18n.translate("createWorld.customize.custom.fixedBiome"), true, this, -1.0F, 37.0F, this.field_10437.field_10046),
            new class_2307(163, I18n.translate("createWorld.customize.custom.biomeSize"), true, this, 1.0F, 8.0F, this.field_10437.field_10047),
            new class_2307(164, I18n.translate("createWorld.customize.custom.riverSize"), true, this, 1.0F, 5.0F, this.field_10437.field_10048)
        };
        class_2306[] var2 = new class_2306[]{
            new class_2305(416, I18n.translate("tile.dirt.name"), false),
            null,
            new class_2307(165, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10049),
            new class_2307(166, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10050),
            new class_2307(167, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10051),
            new class_2307(168, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10052),
            new class_2305(417, I18n.translate("tile.gravel.name"), false),
            null,
            new class_2307(169, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10053),
            new class_2307(170, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10054),
            new class_2307(171, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10055),
            new class_2307(172, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10056),
            new class_2305(418, I18n.translate("tile.stone.granite.name"), false),
            null,
            new class_2307(173, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10057),
            new class_2307(174, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10058),
            new class_2307(175, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10059),
            new class_2307(176, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10060),
            new class_2305(419, I18n.translate("tile.stone.diorite.name"), false),
            null,
            new class_2307(177, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10061),
            new class_2307(178, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10062),
            new class_2307(179, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10063),
            new class_2307(180, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10064),
            new class_2305(420, I18n.translate("tile.stone.andesite.name"), false),
            null,
            new class_2307(181, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10065),
            new class_2307(182, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10068),
            new class_2307(183, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10069),
            new class_2307(184, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10070),
            new class_2305(421, I18n.translate("tile.oreCoal.name"), false),
            null,
            new class_2307(185, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10071),
            new class_2307(186, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10072),
            new class_2307(187, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10073),
            new class_2307(189, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10074),
            new class_2305(422, I18n.translate("tile.oreIron.name"), false),
            null,
            new class_2307(190, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10075),
            new class_2307(191, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10076),
            new class_2307(192, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10077),
            new class_2307(193, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10078),
            new class_2305(423, I18n.translate("tile.oreGold.name"), false),
            null,
            new class_2307(194, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10079),
            new class_2307(195, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10080),
            new class_2307(196, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10081),
            new class_2307(197, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10082),
            new class_2305(424, I18n.translate("tile.oreRedstone.name"), false),
            null,
            new class_2307(198, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10083),
            new class_2307(199, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10084),
            new class_2307(200, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10085),
            new class_2307(201, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10086),
            new class_2305(425, I18n.translate("tile.oreDiamond.name"), false),
            null,
            new class_2307(202, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10087),
            new class_2307(203, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10088),
            new class_2307(204, I18n.translate("createWorld.customize.custom.minHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10089),
            new class_2307(205, I18n.translate("createWorld.customize.custom.maxHeight"), false, this, 0.0F, 255.0F, this.field_10437.field_10090),
            new class_2305(426, I18n.translate("tile.oreLapis.name"), false),
            null,
            new class_2307(206, I18n.translate("createWorld.customize.custom.size"), false, this, 1.0F, 50.0F, this.field_10437.field_10091),
            new class_2307(207, I18n.translate("createWorld.customize.custom.count"), false, this, 0.0F, 40.0F, this.field_10437.field_10092),
            new class_2307(208, I18n.translate("createWorld.customize.custom.center"), false, this, 0.0F, 255.0F, this.field_10437.field_10093),
            new class_2307(209, I18n.translate("createWorld.customize.custom.spread"), false, this, 0.0F, 255.0F, this.field_10437.field_10066)
        };
        class_2306[] var3 = new class_2306[]{
            new class_2307(100, I18n.translate("createWorld.customize.custom.mainNoiseScaleX"), false, this, 1.0F, 5000.0F, this.field_10437.field_10101),
            new class_2307(101, I18n.translate("createWorld.customize.custom.mainNoiseScaleY"), false, this, 1.0F, 5000.0F, this.field_10437.field_10102),
            new class_2307(102, I18n.translate("createWorld.customize.custom.mainNoiseScaleZ"), false, this, 1.0F, 5000.0F, this.field_10437.field_10103),
            new class_2307(103, I18n.translate("createWorld.customize.custom.depthNoiseScaleX"), false, this, 1.0F, 2000.0F, this.field_10437.field_10098),
            new class_2307(104, I18n.translate("createWorld.customize.custom.depthNoiseScaleZ"), false, this, 1.0F, 2000.0F, this.field_10437.field_10099),
            new class_2307(105, I18n.translate("createWorld.customize.custom.depthNoiseScaleExponent"), false, this, 0.01F, 20.0F, this.field_10437.field_10100),
            new class_2307(106, I18n.translate("createWorld.customize.custom.baseSize"), false, this, 1.0F, 25.0F, this.field_10437.field_10104),
            new class_2307(107, I18n.translate("createWorld.customize.custom.coordinateScale"), false, this, 1.0F, 6000.0F, this.field_10437.field_10094),
            new class_2307(108, I18n.translate("createWorld.customize.custom.heightScale"), false, this, 1.0F, 6000.0F, this.field_10437.field_10095),
            new class_2307(109, I18n.translate("createWorld.customize.custom.stretchY"), false, this, 0.01F, 50.0F, this.field_10437.field_10105),
            new class_2307(110, I18n.translate("createWorld.customize.custom.upperLimitScale"), false, this, 1.0F, 5000.0F, this.field_10437.field_10096),
            new class_2307(111, I18n.translate("createWorld.customize.custom.lowerLimitScale"), false, this, 1.0F, 5000.0F, this.field_10437.field_10097),
            new class_2307(112, I18n.translate("createWorld.customize.custom.biomeDepthWeight"), false, this, 1.0F, 20.0F, this.field_10437.field_10106),
            new class_2307(113, I18n.translate("createWorld.customize.custom.biomeDepthOffset"), false, this, 0.0F, 20.0F, this.field_10437.field_10107),
            new class_2307(114, I18n.translate("createWorld.customize.custom.biomeScaleWeight"), false, this, 1.0F, 20.0F, this.field_10437.field_10108),
            new class_2307(115, I18n.translate("createWorld.customize.custom.biomeScaleOffset"), false, this, 0.0F, 20.0F, this.field_10437.field_10109)
        };
        class_2306[] var4 = new class_2306[]{
            new class_2305(400, I18n.translate("createWorld.customize.custom.mainNoiseScaleX") + ":", false),
            new class_2303(132, String.format("%5.3f", this.field_10437.field_10101), false, this.floatVerifier),
            new class_2305(401, I18n.translate("createWorld.customize.custom.mainNoiseScaleY") + ":", false),
            new class_2303(133, String.format("%5.3f", this.field_10437.field_10102), false, this.floatVerifier),
            new class_2305(402, I18n.translate("createWorld.customize.custom.mainNoiseScaleZ") + ":", false),
            new class_2303(134, String.format("%5.3f", this.field_10437.field_10103), false, this.floatVerifier),
            new class_2305(403, I18n.translate("createWorld.customize.custom.depthNoiseScaleX") + ":", false),
            new class_2303(135, String.format("%5.3f", this.field_10437.field_10098), false, this.floatVerifier),
            new class_2305(404, I18n.translate("createWorld.customize.custom.depthNoiseScaleZ") + ":", false),
            new class_2303(136, String.format("%5.3f", this.field_10437.field_10099), false, this.floatVerifier),
            new class_2305(405, I18n.translate("createWorld.customize.custom.depthNoiseScaleExponent") + ":", false),
            new class_2303(137, String.format("%2.3f", this.field_10437.field_10100), false, this.floatVerifier),
            new class_2305(406, I18n.translate("createWorld.customize.custom.baseSize") + ":", false),
            new class_2303(138, String.format("%2.3f", this.field_10437.field_10104), false, this.floatVerifier),
            new class_2305(407, I18n.translate("createWorld.customize.custom.coordinateScale") + ":", false),
            new class_2303(139, String.format("%5.3f", this.field_10437.field_10094), false, this.floatVerifier),
            new class_2305(408, I18n.translate("createWorld.customize.custom.heightScale") + ":", false),
            new class_2303(140, String.format("%5.3f", this.field_10437.field_10095), false, this.floatVerifier),
            new class_2305(409, I18n.translate("createWorld.customize.custom.stretchY") + ":", false),
            new class_2303(141, String.format("%2.3f", this.field_10437.field_10105), false, this.floatVerifier),
            new class_2305(410, I18n.translate("createWorld.customize.custom.upperLimitScale") + ":", false),
            new class_2303(142, String.format("%5.3f", this.field_10437.field_10096), false, this.floatVerifier),
            new class_2305(411, I18n.translate("createWorld.customize.custom.lowerLimitScale") + ":", false),
            new class_2303(143, String.format("%5.3f", this.field_10437.field_10097), false, this.floatVerifier),
            new class_2305(412, I18n.translate("createWorld.customize.custom.biomeDepthWeight") + ":", false),
            new class_2303(144, String.format("%2.3f", this.field_10437.field_10106), false, this.floatVerifier),
            new class_2305(413, I18n.translate("createWorld.customize.custom.biomeDepthOffset") + ":", false),
            new class_2303(145, String.format("%2.3f", this.field_10437.field_10107), false, this.floatVerifier),
            new class_2305(414, I18n.translate("createWorld.customize.custom.biomeScaleWeight") + ":", false),
            new class_2303(146, String.format("%2.3f", this.field_10437.field_10108), false, this.floatVerifier),
            new class_2305(415, I18n.translate("createWorld.customize.custom.biomeScaleOffset") + ":", false),
            new class_2303(147, String.format("%2.3f", this.field_10437.field_10109), false, this.floatVerifier)
        };
        this.settingsWidget = new PagedEntryListWidget(this.client, this.width, this.height, 32, this.height - 32, 25, this, var1, var2, var3, var4);

        for (int var5 = 0; var5 < 4; var5++) {
            this.pageNames[var5] = I18n.translate("createWorld.customize.custom.page" + var5);
        }

        this.initButtons();
    }

    public String getPropsAsString() {
        return this.field_10437.toString().replace("\n", "");
    }

    public void loadProps(String var1) {
        if (var1 != null && var1.length() != 0) {
            this.field_10437 = class_2254.method_9186(var1);
        } else {
            this.field_10437 = new class_2254();
        }
    }

    @Override
    public void method_9495(int var1, String var2) {
        float var3 = 0.0F;

        try {
            var3 = Float.parseFloat(var2);
        } catch (NumberFormatException var5) {
        }

        float var4 = 0.0F;
        switch (var1) {
            case 132:
                var4 = this.field_10437.field_10101 = MathHelper.clamp(var3, 1.0F, 5000.0F);
                break;
            case 133:
                var4 = this.field_10437.field_10102 = MathHelper.clamp(var3, 1.0F, 5000.0F);
                break;
            case 134:
                var4 = this.field_10437.field_10103 = MathHelper.clamp(var3, 1.0F, 5000.0F);
                break;
            case 135:
                var4 = this.field_10437.field_10098 = MathHelper.clamp(var3, 1.0F, 2000.0F);
                break;
            case 136:
                var4 = this.field_10437.field_10099 = MathHelper.clamp(var3, 1.0F, 2000.0F);
                break;
            case 137:
                var4 = this.field_10437.field_10100 = MathHelper.clamp(var3, 0.01F, 20.0F);
                break;
            case 138:
                var4 = this.field_10437.field_10104 = MathHelper.clamp(var3, 1.0F, 25.0F);
                break;
            case 139:
                var4 = this.field_10437.field_10094 = MathHelper.clamp(var3, 1.0F, 6000.0F);
                break;
            case 140:
                var4 = this.field_10437.field_10095 = MathHelper.clamp(var3, 1.0F, 6000.0F);
                break;
            case 141:
                var4 = this.field_10437.field_10105 = MathHelper.clamp(var3, 0.01F, 50.0F);
                break;
            case 142:
                var4 = this.field_10437.field_10096 = MathHelper.clamp(var3, 1.0F, 5000.0F);
                break;
            case 143:
                var4 = this.field_10437.field_10097 = MathHelper.clamp(var3, 1.0F, 5000.0F);
                break;
            case 144:
                var4 = this.field_10437.field_10106 = MathHelper.clamp(var3, 1.0F, 20.0F);
                break;
            case 145:
                var4 = this.field_10437.field_10107 = MathHelper.clamp(var3, 0.0F, 20.0F);
                break;
            case 146:
                var4 = this.field_10437.field_10108 = MathHelper.clamp(var3, 1.0F, 20.0F);
                break;
            case 147:
                var4 = this.field_10437.field_10109 = MathHelper.clamp(var3, 0.0F, 20.0F);
        }

        if (var4 != var3 && var3 != 0.0F) {
            ((TextFieldWidget)this.settingsWidget.getWidget(var1)).setText(this.getFormattedValue(var1, var4));
        }

        ((SliderWidget)this.settingsWidget.getWidget(var1 - 132 + 100)).setSliderValue(var4, false);
        if (!this.field_10437.equals(this.field_10436)) {
            this.setModified(true);
        }
    }

    private void setModified(boolean var1) {
        this.modified = var1;
        this.resetToDefaultsButton.active = var1;
    }

    @Override
    public String method_9464(int var1, String var2, float var3) {
        return var2 + ": " + this.getFormattedValue(var1, var3);
    }

    private String getFormattedValue(int var1, float var2) {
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
                    Biome var4 = Biome.getBiomes()[(int)var2 + 2];
                    return var4 != null ? var4.name : "?";
                } else {
                    Biome var3 = Biome.getBiomes()[(int)var2];
                    return var3 != null ? var3.name : "?";
                }
        }
    }

    @Override
    public void method_9496(int var1, boolean var2) {
        switch (var1) {
            case 148:
                this.field_10437.field_10111 = var2;
                break;
            case 149:
                this.field_10437.field_10112 = var2;
                break;
            case 150:
                this.field_10437.field_10114 = var2;
                break;
            case 151:
                this.field_10437.field_10115 = var2;
                break;
            case 152:
                this.field_10437.field_10116 = var2;
                break;
            case 153:
                this.field_10437.field_10117 = var2;
                break;
            case 154:
                this.field_10437.field_10040 = var2;
                break;
            case 155:
                this.field_10437.field_10041 = var2;
                break;
            case 156:
                this.field_10437.field_10043 = var2;
                break;
            case 161:
                this.field_10437.field_10045 = var2;
                break;
            case 210:
                this.field_10437.field_10118 = var2;
        }

        if (!this.field_10437.equals(this.field_10436)) {
            this.setModified(true);
        }
    }

    @Override
    public void method_9494(int var1, float var2) {
        switch (var1) {
            case 100:
                this.field_10437.field_10101 = var2;
                break;
            case 101:
                this.field_10437.field_10102 = var2;
                break;
            case 102:
                this.field_10437.field_10103 = var2;
                break;
            case 103:
                this.field_10437.field_10098 = var2;
                break;
            case 104:
                this.field_10437.field_10099 = var2;
                break;
            case 105:
                this.field_10437.field_10100 = var2;
                break;
            case 106:
                this.field_10437.field_10104 = var2;
                break;
            case 107:
                this.field_10437.field_10094 = var2;
                break;
            case 108:
                this.field_10437.field_10095 = var2;
                break;
            case 109:
                this.field_10437.field_10105 = var2;
                break;
            case 110:
                this.field_10437.field_10096 = var2;
                break;
            case 111:
                this.field_10437.field_10097 = var2;
                break;
            case 112:
                this.field_10437.field_10106 = var2;
                break;
            case 113:
                this.field_10437.field_10107 = var2;
                break;
            case 114:
                this.field_10437.field_10108 = var2;
                break;
            case 115:
                this.field_10437.field_10109 = var2;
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
                this.field_10437.field_10113 = (int)var2;
                break;
            case 158:
                this.field_10437.field_10042 = (int)var2;
                break;
            case 159:
                this.field_10437.field_10044 = (int)var2;
                break;
            case 160:
                this.field_10437.field_10110 = (int)var2;
                break;
            case 162:
                this.field_10437.field_10046 = (int)var2;
                break;
            case 163:
                this.field_10437.field_10047 = (int)var2;
                break;
            case 164:
                this.field_10437.field_10048 = (int)var2;
                break;
            case 165:
                this.field_10437.field_10049 = (int)var2;
                break;
            case 166:
                this.field_10437.field_10050 = (int)var2;
                break;
            case 167:
                this.field_10437.field_10051 = (int)var2;
                break;
            case 168:
                this.field_10437.field_10052 = (int)var2;
                break;
            case 169:
                this.field_10437.field_10053 = (int)var2;
                break;
            case 170:
                this.field_10437.field_10054 = (int)var2;
                break;
            case 171:
                this.field_10437.field_10055 = (int)var2;
                break;
            case 172:
                this.field_10437.field_10056 = (int)var2;
                break;
            case 173:
                this.field_10437.field_10057 = (int)var2;
                break;
            case 174:
                this.field_10437.field_10058 = (int)var2;
                break;
            case 175:
                this.field_10437.field_10059 = (int)var2;
                break;
            case 176:
                this.field_10437.field_10060 = (int)var2;
                break;
            case 177:
                this.field_10437.field_10061 = (int)var2;
                break;
            case 178:
                this.field_10437.field_10062 = (int)var2;
                break;
            case 179:
                this.field_10437.field_10063 = (int)var2;
                break;
            case 180:
                this.field_10437.field_10064 = (int)var2;
                break;
            case 181:
                this.field_10437.field_10065 = (int)var2;
                break;
            case 182:
                this.field_10437.field_10068 = (int)var2;
                break;
            case 183:
                this.field_10437.field_10069 = (int)var2;
                break;
            case 184:
                this.field_10437.field_10070 = (int)var2;
                break;
            case 185:
                this.field_10437.field_10071 = (int)var2;
                break;
            case 186:
                this.field_10437.field_10072 = (int)var2;
                break;
            case 187:
                this.field_10437.field_10073 = (int)var2;
                break;
            case 189:
                this.field_10437.field_10074 = (int)var2;
                break;
            case 190:
                this.field_10437.field_10075 = (int)var2;
                break;
            case 191:
                this.field_10437.field_10076 = (int)var2;
                break;
            case 192:
                this.field_10437.field_10077 = (int)var2;
                break;
            case 193:
                this.field_10437.field_10078 = (int)var2;
                break;
            case 194:
                this.field_10437.field_10079 = (int)var2;
                break;
            case 195:
                this.field_10437.field_10080 = (int)var2;
                break;
            case 196:
                this.field_10437.field_10081 = (int)var2;
                break;
            case 197:
                this.field_10437.field_10082 = (int)var2;
                break;
            case 198:
                this.field_10437.field_10083 = (int)var2;
                break;
            case 199:
                this.field_10437.field_10084 = (int)var2;
                break;
            case 200:
                this.field_10437.field_10085 = (int)var2;
                break;
            case 201:
                this.field_10437.field_10086 = (int)var2;
                break;
            case 202:
                this.field_10437.field_10087 = (int)var2;
                break;
            case 203:
                this.field_10437.field_10088 = (int)var2;
                break;
            case 204:
                this.field_10437.field_10089 = (int)var2;
                break;
            case 205:
                this.field_10437.field_10090 = (int)var2;
                break;
            case 206:
                this.field_10437.field_10091 = (int)var2;
                break;
            case 207:
                this.field_10437.field_10092 = (int)var2;
                break;
            case 208:
                this.field_10437.field_10093 = (int)var2;
                break;
            case 209:
                this.field_10437.field_10066 = (int)var2;
        }

        if (var1 >= 100 && var1 < 116) {
            DrawableHelper var3 = this.settingsWidget.getWidget(var1 - 100 + 132);
            if (var3 != null) {
                ((TextFieldWidget)var3).setText(this.getFormattedValue(var1, var2));
            }
        }

        if (!this.field_10437.equals(this.field_10436)) {
            this.setModified(true);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            switch (var1.id) {
                case 300:
                    this.parent.generatorOptions = this.field_10437.toString();
                    this.client.setScreen(this.parent);
                    break;
                case 301:
                    for (int var2 = 0; var2 < this.settingsWidget.getEntryCount(); var2++) {
                        class_2304 var3 = this.settingsWidget.method_9485(var2);
                        DrawableHelper var4 = var3.method_9498();
                        if (var4 instanceof ButtonWidget) {
                            ButtonWidget var5 = (ButtonWidget)var4;
                            if (var5 instanceof SliderWidget) {
                                float var6 = ((SliderWidget)var5).getProgress() * (0.75F + this.random.nextFloat() * 0.5F)
                                    + (this.random.nextFloat() * 0.1F - 0.05F);
                                ((SliderWidget)var5).setSliderProgress(MathHelper.clamp(var6, 0.0F, 1.0F));
                            } else if (var5 instanceof SwitchWidget) {
                                ((SwitchWidget)var5).setValue(this.random.nextBoolean());
                            }
                        }

                        DrawableHelper var8 = var3.method_9507();
                        if (var8 instanceof ButtonWidget) {
                            ButtonWidget var9 = (ButtonWidget)var8;
                            if (var9 instanceof SliderWidget) {
                                float var7 = ((SliderWidget)var9).getProgress() * (0.75F + this.random.nextFloat() * 0.5F)
                                    + (this.random.nextFloat() * 0.1F - 0.05F);
                                ((SliderWidget)var9).setSliderProgress(MathHelper.clamp(var7, 0.0F, 1.0F));
                            } else if (var9 instanceof SwitchWidget) {
                                ((SwitchWidget)var9).setValue(this.random.nextBoolean());
                            }
                        }
                    }
                    break;
                case 302:
                    this.settingsWidget.previousPage();
                    this.initButtons();
                    break;
                case 303:
                    this.settingsWidget.nextPage();
                    this.initButtons();
                    break;
                case 304:
                    if (this.modified) {
                        this.resetToDefaults(304);
                    }
                    break;
                case 305:
                    this.client.setScreen(new CustomizedWorldPresetsScreen(this));
                    break;
                case 306:
                    this.checkConfirmation();
                    break;
                case 307:
                    this.buttonLastPushed = 0;
                    this.checkConfirmation();
            }
        }
    }

    private void resetToDefaults() {
        this.field_10437.method_9185();
        this.initPages();
        this.setModified(false);
    }

    private void resetToDefaults(int var1) {
        this.buttonLastPushed = var1;
        this.setConfirmationButtons(true);
    }

    private void checkConfirmation() {
        switch (this.buttonLastPushed) {
            case 300:
                this.buttonClicked((SwitchWidget)this.settingsWidget.getWidget(300));
                break;
            case 304:
                this.resetToDefaults();
        }

        this.buttonLastPushed = 0;
        this.cancelled = true;
        this.setConfirmationButtons(false);
    }

    private void setConfirmationButtons(boolean var1) {
        this.yesButton.visible = var1;
        this.noButton.visible = var1;
        this.randomizeButton.active = !var1;
        this.doneButton.active = !var1;
        this.previousButton.active = !var1;
        this.nextButton.active = !var1;
        this.resetToDefaultsButton.active = this.modified && !var1;
        this.presetsButton.active = !var1;
        this.settingsWidget.setActive(!var1);
    }

    private void initButtons() {
        this.previousButton.active = this.settingsWidget.getCurrentPageId() != 0;
        this.nextButton.active = this.settingsWidget.getCurrentPageId() != this.settingsWidget.getMaxPages() - 1;
        this.page = I18n.translate("book.pageIndicator", this.settingsWidget.getCurrentPageId() + 1, this.settingsWidget.getMaxPages());
        this.subtitle = this.pageNames[this.settingsWidget.getCurrentPageId()];
        this.randomizeButton.active = this.settingsWidget.getCurrentPageId() != this.settingsWidget.getMaxPages() - 1;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        super.keyPressed(var1, var2);
        if (this.buttonLastPushed == 0) {
            switch (var2) {
                case 200:
                    this.updateValue(1.0F);
                    break;
                case 208:
                    this.updateValue(-1.0F);
                    break;
                default:
                    this.settingsWidget.updateText(var1, var2);
            }
        }
    }

    private void updateValue(float var1) {
        DrawableHelper var2 = this.settingsWidget.getCurrentWidget();
        if (var2 instanceof TextFieldWidget) {
            float var3 = var1;
            if (Screen.hasShiftDown()) {
                var3 *= 0.1F;
                if (Screen.hasControlDown()) {
                    var3 *= 0.1F;
                }
            } else if (Screen.hasControlDown()) {
                var3 *= 10.0F;
                if (Screen.hasAltDown()) {
                    var3 *= 10.0F;
                }
            }

            TextFieldWidget var4 = (TextFieldWidget)var2;
            Float var5 = Floats.tryParse(var4.getText());
            if (var5 != null) {
                var5 = var5 + var3;
                int var6 = var4.getId();
                String var7 = this.getFormattedValue(var4.getId(), var5);
                var4.setText(var7);
                this.method_9495(var6, var7);
            }
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        if (this.buttonLastPushed == 0 && !this.cancelled) {
            this.settingsWidget.mouseClicked(var1, var2, var3);
        }
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        super.mouseReleased(var1, var2, var3);
        if (this.cancelled) {
            this.cancelled = false;
        } else if (this.buttonLastPushed == 0) {
            this.settingsWidget.mouseReleased(var1, var2, var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.settingsWidget.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 2, 16777215);
        this.drawCenteredString(this.textRenderer, this.page, this.width / 2, 12, 16777215);
        this.drawCenteredString(this.textRenderer, this.subtitle, this.width / 2, 22, 16777215);
        super.render(var1, var2, var3);
        if (this.buttonLastPushed != 0) {
            fill(0, 0, this.width, this.height, Integer.MIN_VALUE);
            this.drawHorizontalLine(this.width / 2 - 91, this.width / 2 + 90, 99, -2039584);
            this.drawHorizontalLine(this.width / 2 - 91, this.width / 2 + 90, 185, -6250336);
            this.drawVerticalLine(this.width / 2 - 91, 99, 185, -2039584);
            this.drawVerticalLine(this.width / 2 + 90, 99, 185, -6250336);
            float var4 = 85.0F;
            float var5 = 180.0F;
            GlStateManager.disableLighting();
            GlStateManager.disableFog();
            Tessellator var6 = Tessellator.getInstance();
            BufferBuilder var7 = var6.getBuffer();
            this.client.getTextureManager().bindTexture(OPTIONS_BACKGROUND_TEXTURE);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            float var8 = 32.0F;
            var7.method_21806();
            var7.method_21807(4210752);
            var7.method_9728(this.width / 2 - 90, 185.0, 0.0, 0.0, 2.65625);
            var7.method_9728(this.width / 2 + 90, 185.0, 0.0, 5.625, 2.65625);
            var7.method_9728(this.width / 2 + 90, 100.0, 0.0, 5.625, 0.0);
            var7.method_9728(this.width / 2 - 90, 100.0, 0.0, 0.0, 0.0);
            var6.method_9927();
            this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.custom.confirmTitle"), this.width / 2, 105, 16777215);
            this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.custom.confirm1"), this.width / 2, 125, 16777215);
            this.drawCenteredString(this.textRenderer, I18n.translate("createWorld.customize.custom.confirm2"), this.width / 2, 135, 16777215);
            this.yesButton.render(this.client, var1, var2);
            this.noButton.render(this.client, var1, var2);
        }
    }
}

