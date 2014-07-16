package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.OptionListWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class VideoOptionsScreen extends Screen {
    private Screen parent;
    protected String title = "Video Settings";
    private GameOptions options;
    private EntryListWidget listWidget;
    private static final GameOptions__Option[] VIDEO_OPTIONS = new GameOptions__Option[]{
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
        GameOptions__Option.USE_FULLSCREEN,
        GameOptions__Option.ENABLE_VSYNC,
        GameOptions__Option.MAPMAP_LEVELS,
        GameOptions__Option.BLOCK_ALTERNATIVES,
        GameOptions__Option.USE_VBO
    };

    public VideoOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        this.title = I18n.translate("options.videoTitle");
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height - 27, I18n.translate("gui.done")));
        if (GLX.isNvidia) {
            this.listWidget = new OptionListWidget(this.minecraft, this.width, this.height, 32, this.height - 32, 25, VIDEO_OPTIONS);
        } else {
            GameOptions__Option[] var1 = new GameOptions__Option[VIDEO_OPTIONS.length - 1];
            int var2 = 0;

            for (GameOptions__Option var6 : VIDEO_OPTIONS) {
                if (var6 != GameOptions__Option.ADVANCED_OPENGL && (var6 != GameOptions__Option.USE_VBO || GLX.useVbos)) {
                    var1[var2] = var6;
                    var2++;
                }
            }

            this.listWidget = new OptionListWidget(this.minecraft, this.width, this.height, 32, this.height - 32, 25, var1);
        }
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.listWidget.handleMouse();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            }
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        int var4 = this.options.guiScale;
        super.mouseClicked(var1, var2, var3);
        this.listWidget.mouseClicked(var1, var2, var3);
        if (this.options.guiScale != var4) {
            Window var5 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
            int var6 = var5.getWidth();
            int var7 = var5.getHeight();
            this.init(this.minecraft, var6, var7);
        }
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        int var4 = this.options.guiScale;
        super.mouseReleased(var1, var2, var3);
        this.listWidget.mouseReleased(var1, var2, var3);
        if (this.options.guiScale != var4) {
            Window var5 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
            int var6 = var5.getWidth();
            int var7 = var5.getHeight();
            this.init(this.minecraft, var6, var7);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.listWidget.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 5, 16777215);
        super.render(var1, var2, var3);
    }
}

