package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.OptionListWidget;
import net.minecraft.client.options.FullscreenOption;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public class VideoOptionsScreen extends Screen {
    private final Screen parent;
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
    private int f_35071086;

    public VideoOptionsScreen(Screen screen, GameOptions gameOptions) {
        super(new TranslatableText("options.videoTitle"));
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    protected void init() {
        this.f_35071086 = this.options.mipmapLevels;
        this.listWidget = new OptionListWidget(this.minecraft, this.width, this.height, 32, this.height - 32, 25);
        this.listWidget.m_82784223(new FullscreenOption(this.minecraft.window));
        this.listWidget.m_91865538(VIDEO_OPTIONS);
        this.children.add(this.listWidget);
        this.addButton(new C_01559903(this.width / 2 - 100, this.height - 27, 200, 20, I18n.translate("gui.done"), c_01559903 -> {
            this.minecraft.options.save();
            this.minecraft.window.changeFullscreenVideoMode();
            this.minecraft.openScreen(this.parent);
        }));
    }

    @Override
    public void removed() {
        if (this.options.mipmapLevels != this.f_35071086) {
            this.minecraft.getBlocksAtlas().setMaxMipLevel(this.options.mipmapLevels);
            this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
            this.minecraft.getBlocksAtlas().setFilter(false, this.options.mipmapLevels > 0);
            this.minecraft.reloadResourcesAsync();
        }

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
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 5, 16777215);
        super.render(i, j, f);
    }
}

