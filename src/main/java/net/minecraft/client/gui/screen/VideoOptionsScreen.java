package net.minecraft.client.gui.screen;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionListWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class VideoOptionsScreen extends Screen {
    private final Screen parent;
    protected String title = "Video Settings";
    private final GameOptions options;
    private OptionListWidget listWidget;
    private static final Option[] VIDEO_OPTIONS = new Option[]{
        Option.GRAPHICS,
        Option.RENDER_DISTANCE,
        Option.AMBIENT_OCCLUSION,
        Option.FRANERATE_LIMIT,
        Option.ENABLE_VSYNC,
        Option.VIEW_BOBBING,
        Option.GUI_SCALE,
        Option.ATTACK_INDICATOR,
        Option.GAMMA,
        Option.RENDER_CLOUDS,
        Option.USE_FULLSCREEN,
        Option.PARTICLES,
        Option.MIPMAP_LEVELS,
        Option.ENTITY_SHADOWS,
        Option.BIOME_BLEND_RADIUS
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
        this.addButton(new ButtonWidget(this.width / 2 - 100, this.height - 27, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                VideoOptionsScreen.this.minecraft.options.save();
                VideoOptionsScreen.this.minecraft.window.changeFullscreenVideoMode();
                VideoOptionsScreen.this.minecraft.openScreen(VideoOptionsScreen.this.parent);
            }
        });
        this.listWidget = new OptionListWidget(this.minecraft, this.width, this.height, 32, this.height - 32, 25, VIDEO_OPTIONS);
        this.children.add(this.listWidget);
    }

    @Override
    public void removed() {
        this.minecraft.options.save();
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        int j = this.options.guiScale;
        if (super.mouseClicked(d, e, i)) {
            if (this.options.guiScale != j) {
                this.minecraft.onFramebufferResize();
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
                this.minecraft.onFramebufferResize();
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

