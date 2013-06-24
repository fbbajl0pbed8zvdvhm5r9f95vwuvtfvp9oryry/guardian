package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.render.Window;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class VideoOptionsScreen extends Screen {
    private Screen parent;
    protected String title = "Video Settings";
    private GameOptions options;
    private boolean is64BitJava;
    private static GameOptions__Option[] VIDEO_OPTIONS = new GameOptions__Option[]{
        GameOptions__Option.GRAPHICS,
        GameOptions__Option.RENDER_DISTANCE,
        GameOptions__Option.AMBIENT_OCCLUSION,
        GameOptions__Option.FRAMERATE_LIMIT,
        GameOptions__Option.ANAGLYPH,
        GameOptions__Option.VIEW_BOBBING,
        GameOptions__Option.GUI_SCALE,
        GameOptions__Option.ADVANCED_OPENGL,
        GameOptions__Option.GAMMA,
        GameOptions__Option.RENDER_CLOUDS,
        GameOptions__Option.PARTICLES,
        GameOptions__Option.USE_SERVER_TEXTURES,
        GameOptions__Option.USE_FULLSCREEN,
        GameOptions__Option.ENABLE_VSYNC
    };

    public VideoOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        this.title = I18n.translate("options.videoTitle");
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, I18n.translate("gui.done")));
        this.is64BitJava = false;
        String[] var1 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

        for (String var5 : var1) {
            String var6 = System.getProperty(var5);
            if (var6 != null && var6.contains("64")) {
                this.is64BitJava = true;
                break;
            }
        }

        int var8 = 0;
        int var9 = this.is64BitJava ? 0 : -15;

        for (GameOptions__Option var7 : VIDEO_OPTIONS) {
            if (var7.isFloat()) {
                this.buttons
                    .add(
                        new OptionSliderWidget(
                            var7.getId(),
                            this.width / 2 - 155 + var8 % 2 * 160,
                            this.height / 7 + var9 + 24 * (var8 >> 1),
                            var7,
                            this.options.getAsString(var7),
                            this.options.getFloat(var7)
                        )
                    );
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var7.getId(),
                            this.width / 2 - 155 + var8 % 2 * 160,
                            this.height / 7 + var9 + 24 * (var8 >> 1),
                            var7,
                            this.options.getAsString(var7)
                        )
                    );
            }

            var8++;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            int var2 = this.options.guiScale;
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                this.options.set(((OptionButtonWidget)var1).getOption(), 1);
                var1.message = this.options.getAsString(GameOptions__Option.byId(var1.id));
            }

            if (var1.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            }

            if (this.options.guiScale != var2) {
                Window var3 = new Window(this.minecraft.options, this.minecraft.width, this.minecraft.height);
                int var4 = var3.getWidth();
                int var5 = var3.getHeight();
                this.init(this.minecraft, var4, var5);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, this.is64BitJava ? 20 : 5, 16777215);
        if (!this.is64BitJava && this.options.viewDistance == 0) {
            this.drawCenteredString(this.textRenderer, I18n.translate("options.farWarning1"), this.width / 2, this.height / 6 + 144 + 1, 11468800);
            this.drawCenteredString(this.textRenderer, I18n.translate("options.farWarning2"), this.width / 2, this.height / 6 + 144 + 13, 11468800);
        }

        super.render(var1, var2, var3);
    }
}

