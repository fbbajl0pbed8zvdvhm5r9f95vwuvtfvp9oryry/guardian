package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_394;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.Window;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class VideoOptionsScreen extends Screen {
    private Screen parent;
    protected String title = "Video Settings";
    private GameOptions field_1296;
    private boolean field_1297 = false;
    private static GameOption[] field_1298 = new GameOption[]{
        GameOption.GRAPHICS,
        GameOption.RENDER_DISTANCE,
        GameOption.AMBIENT_OCCLUSION,
        GameOption.FRAMERATE_LIMIT,
        GameOption.ANAGLYPH,
        GameOption.VIEW_BOBBING,
        GameOption.GUI_SCALE,
        GameOption.ADVANCED_OPENGL,
        GameOption.GAMMA,
        GameOption.RENDER_CLOUDS,
        GameOption.PARTICLES,
        GameOption.USE_SERVER_TEXTURES,
        GameOption.USE_FULLSCREEN,
        GameOption.ENABLE_VSYNC
    };

    public VideoOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.field_1296 = var2;
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.title = var1.translate("options.videoTitle");
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, var1.translate("gui.done")));
        this.field_1297 = false;
        String[] var2 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

        for (String var6 : var2) {
            String var7 = System.getProperty(var6);
            if (var7 != null && var7.contains("64")) {
                this.field_1297 = true;
                break;
            }
        }

        int var9 = 0;
        int var10 = this.field_1297 ? 0 : -15;

        for (GameOption var8 : field_1298) {
            if (var8.method_879()) {
                this.buttons
                    .add(
                        new class_394(
                            var8.method_882(),
                            this.width / 2 - 155 + var9 % 2 * 160,
                            this.height / 7 + var10 + 24 * (var9 >> 1),
                            var8,
                            this.field_1296.getStringOption(var8),
                            this.field_1296.getFLoatOption(var8)
                        )
                    );
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var8.method_882(),
                            this.width / 2 - 155 + var9 % 2 * 160,
                            this.height / 7 + var10 + 24 * (var9 >> 1),
                            var8,
                            this.field_1296.getStringOption(var8)
                        )
                    );
            }

            var9++;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            int var2 = this.field_1296.guiScale;
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                this.field_1296.setOption(((OptionButtonWidget)var1).method_1088(), 1);
                var1.message = this.field_1296.getStringOption(GameOption.method_880(var1.id));
            }

            if (var1.id == 200) {
                this.mc.options.save();
                this.mc.openScreen(this.parent);
            }

            if (this.field_1296.guiScale != var2) {
                Window var3 = new Window(this.mc.options, this.mc.width, this.mc.height);
                int var4 = var3.getWidth();
                int var5 = var3.getHeight();
                this.method_1028(this.mc, var4, var5);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, this.field_1297 ? 20 : 5, 16777215);
        if (!this.field_1297 && this.field_1296.renderDistance == 0) {
            this.drawCenteredString(this.textRenderer, CommonI18n.translate("options.farWarning1"), this.width / 2, this.height / 6 + 144 + 1, 11468800);
            this.drawCenteredString(this.textRenderer, CommonI18n.translate("options.farWarning2"), this.width / 2, this.height / 6 + 144 + 13, 11468800);
        }

        super.render(var1, var2, var3);
    }
}

