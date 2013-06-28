package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_394;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Window;

@Environment(EnvType.CLIENT)
public class VideoOptionsScreen extends Screen {
    private Screen parent;
    protected String title = "Video Settings";
    private GameOptions field_1296;
    private boolean field_1297;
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
        this.title = I18n.method_5933("options.videoTitle");
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, I18n.method_5933("gui.done")));
        this.field_1297 = false;
        String[] var1 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

        for (String var5 : var1) {
            String var6 = System.getProperty(var5);
            if (var6 != null && var6.contains("64")) {
                this.field_1297 = true;
                break;
            }
        }

        int var8 = 0;
        int var9 = this.field_1297 ? 0 : -15;

        for (GameOption var7 : field_1298) {
            if (var7.method_879()) {
                this.buttons
                    .add(
                        new class_394(
                            var7.method_882(),
                            this.width / 2 - 155 + var8 % 2 * 160,
                            this.height / 7 + var9 + 24 * (var8 >> 1),
                            var7,
                            this.field_1296.getStringOption(var7),
                            this.field_1296.getFLoatOption(var7)
                        )
                    );
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var7.method_882(),
                            this.width / 2 - 155 + var8 % 2 * 160,
                            this.height / 7 + var9 + 24 * (var8 >> 1),
                            var7,
                            this.field_1296.getStringOption(var7)
                        )
                    );
            }

            var8++;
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
                this.client.options.save();
                this.client.setScreen(this.parent);
            }

            if (this.field_1296.guiScale != var2) {
                Window var3 = new Window(this.client.options, this.client.width, this.client.height);
                int var4 = var3.getWidth();
                int var5 = var3.getHeight();
                this.init(this.client, var4, var5);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, this.field_1297 ? 20 : 5, 16777215);
        if (!this.field_1297 && this.field_1296.renderDistance == 0) {
            this.drawCenteredString(this.textRenderer, I18n.method_5933("options.farWarning1"), this.width / 2, this.height / 6 + 144 + 1, 11468800);
            this.drawCenteredString(this.textRenderer, I18n.method_5933("options.farWarning2"), this.width / 2, this.height / 6 + 144 + 13, 11468800);
        }

        super.render(var1, var2, var3);
    }
}

