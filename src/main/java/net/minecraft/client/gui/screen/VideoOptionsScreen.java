package net.minecraft.client.gui.screen;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionListWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class VideoOptionsScreen extends Screen {
    private final Screen parent;
    protected String title = "Video Settings";
    private final GameOptions options;
    private OptionListWidget listWidget;
    private static final GameOptions.Option[] VIDEO_OPTIONS = new GameOptions.Option[]{
        GameOptions.Option.GRAPHICS,
        GameOptions.Option.RENDER_DISTANCE,
        GameOptions.Option.AMBIENT_OCCLUSION,
        GameOptions.Option.FRAMERATE_LIMIT,
        GameOptions.Option.ENABLE_VSYNC,
        GameOptions.Option.VIEW_BOBBING,
        GameOptions.Option.GUI_SCALE,
        GameOptions.Option.ATTACK_INDICATOR,
        GameOptions.Option.GAMMA,
        GameOptions.Option.RENDER_CLOUDS,
        GameOptions.Option.USE_FULLSCREEN,
        GameOptions.Option.FULLSCREEN_RESOLUTION,
        GameOptions.Option.PARTICLES,
        GameOptions.Option.MAPMAP_LEVELS,
        GameOptions.Option.USE_VBO,
        GameOptions.Option.ENTITY_SHADOWS
    };

    public VideoOptionsScreen(Screen screen, GameOptions gameOptions) {
        this.parent = screen;
        this.options = gameOptions;
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.listWidget;
    }

    @Override
    protected void init() {
        this.title = I18n.translate("options.videoTitle");
        this.addButton(new ButtonWidget(200, this.width / 2 - 100, this.height - 27, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                VideoOptionsScreen.this.minecraft.options.save();
                VideoOptionsScreen.this.minecraft.window.changeFullscreenVideoMode();
                VideoOptionsScreen.this.minecraft.openScreen(VideoOptionsScreen.this.parent);
            }
        });
        if (GLX.useVbos) {
            this.listWidget = new OptionListWidget(this.minecraft, this.width, this.height, 44, this.height - 44, 25, VIDEO_OPTIONS);
        } else {
            GameOptions.Option[] options = new GameOptions.Option[VIDEO_OPTIONS.length - 1];
            int i = 0;

            for (GameOptions.Option option : VIDEO_OPTIONS) {
                if (option == GameOptions.Option.USE_VBO) {
                    break;
                }

                options[i] = option;
                i++;
            }

            this.listWidget = new OptionListWidget(this.minecraft, this.width, this.height, 44, this.height - 44, 25, options);
        }

        this.children.add(this.listWidget);
    }

    @Override
    public void close() {
        this.minecraft.options.save();
        super.close();
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        int j = this.options.guiScale;
        if (super.mouseClicked(d, e, i)) {
            if (this.options.guiScale != j) {
                Window window = new Window(this.minecraft);
                int k = window.getWidth();
                int l = window.getHeight();
                this.init(this.minecraft, k, l);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        int j = this.options.guiScale;
        if (super.mouseReleased(d, e, i)) {
            return true;
        }

        if (this.listWidget.mouseReleased(d, e, i)) {
            if (this.options.guiScale != j) {
                Window window = new Window(this.minecraft);
                int k = window.getWidth();
                int l = window.getHeight();
                this.init(this.minecraft, k, l);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.listWidget.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 5, 16777215);
        super.render(i, j, f);
    }
}

