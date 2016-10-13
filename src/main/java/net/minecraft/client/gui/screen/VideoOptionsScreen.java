package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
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
    private EntryListWidget listWidget;
    private static final GameOptions.Option[] VIDEO_OPTIONS = new GameOptions.Option[]{
        GameOptions.Option.GRAPHICS,
        GameOptions.Option.RENDER_DISTANCE,
        GameOptions.Option.AMBIENT_OCCLUSION,
        GameOptions.Option.FRAMERATE_LIMIT,
        GameOptions.Option.ANAGLYPH,
        GameOptions.Option.VIEW_BOBBING,
        GameOptions.Option.GUI_SCALE,
        GameOptions.Option.ATTACK_INDICATOR,
        GameOptions.Option.GAMMA,
        GameOptions.Option.RENDER_CLOUDS,
        GameOptions.Option.PARTICLES,
        GameOptions.Option.USE_FULLSCREEN,
        GameOptions.Option.ENABLE_VSYNC,
        GameOptions.Option.MAPMAP_LEVELS,
        GameOptions.Option.USE_VBO,
        GameOptions.Option.ENTITY_SHADOWS
    };

    public VideoOptionsScreen(Screen screen, GameOptions gameOptions) {
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    public void init() {
        this.title = I18n.translate("options.videoTitle");
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height - 27, I18n.translate("gui.done")));
        if (GLX.useVbos) {
            this.listWidget = new OptionListWidget(this.minecraft, this.width, this.height, 32, this.height - 32, 25, VIDEO_OPTIONS);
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

            this.listWidget = new OptionListWidget(this.minecraft, this.width, this.height, 32, this.height - 32, 25, options);
        }
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.listWidget.handleMouse();
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (i == 1) {
            this.minecraft.options.save();
        }

        super.keyPressed(c, i);
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            }
        }
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        int l = this.options.guiScale;
        super.mouseClicked(i, j, k);
        this.listWidget.mouseClicked(i, j, k);
        if (this.options.guiScale != l) {
            Window window = new Window(this.minecraft);
            int m = window.getWidth();
            int n = window.getHeight();
            this.init(this.minecraft, m, n);
        }
    }

    @Override
    protected void mouseReleased(int i, int j, int k) {
        int l = this.options.guiScale;
        super.mouseReleased(i, j, k);
        this.listWidget.mouseReleased(i, j, k);
        if (this.options.guiScale != l) {
            Window window = new Window(this.minecraft);
            int m = window.getWidth();
            int n = window.getHeight();
            this.init(this.minecraft, m, n);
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

