package net.minecraft.client.gui.screen;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.OptionPairWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Window;

@Environment(EnvType.CLIENT)
public class VideoOptionsScreen extends Screen {
    private Screen parent;
    protected String title = "Video Settings";
    private GameOptions options;
    private EntryListWidget list;
    private static final GameOption[] field_1298 = new GameOption[]{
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
        GameOption.USE_FULLSCREEN,
        GameOption.ENABLE_VSYNC,
        GameOption.MIPMAP_LEVELS,
        GameOption.ANISOTROPIC_FILTERING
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
        if (GLX.nvidia) {
            this.list = new OptionPairWidget(this.minecraft, this.width, this.height, 32, this.height - 32, 25, field_1298);
        } else {
            GameOption[] var1 = new GameOption[field_1298.length - 1];
            int var2 = 0;

            for (GameOption var6 : field_1298) {
                if (var6 != GameOption.ADVANCED_OPENGL) {
                    var1[var2] = var6;
                    var2++;
                }
            }

            this.list = new OptionPairWidget(this.minecraft, this.width, this.height, 32, this.height - 32, 25, var1);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 200) {
                this.minecraft.options.save();
                this.minecraft.setScreen(this.parent);
            }
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        int var4 = this.options.guiScale;
        super.mouseClicked(var1, var2, var3);
        this.list.mouseClicked(var1, var2, var3);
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
        this.list.mouseReleased(var1, var2, var3);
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
        this.list.render(var1, var2, var3);
        this.drawCenteredString(this.font, this.title, this.width / 2, 5, 16777215);
        super.render(var1, var2, var3);
    }
}

