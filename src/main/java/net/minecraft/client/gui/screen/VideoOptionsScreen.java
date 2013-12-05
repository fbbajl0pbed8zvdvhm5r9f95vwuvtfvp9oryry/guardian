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
        GameOption.USE_SERVER_TEXTURES,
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
    public void method_21947() {
        this.title = I18n.translate("options.videoTitle");
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(200, this.field_22535 / 2 - 100, this.field_22536 - 27, I18n.translate("gui.done")));
        if (GLX.nvidia) {
            this.list = new OptionPairWidget(this.field_22534, this.field_22535, this.field_22536, 32, this.field_22536 - 32, 25, field_1298);
        } else {
            GameOption[] var1 = new GameOption[field_1298.length - 1];
            int var2 = 0;

            for (GameOption var6 : field_1298) {
                if (var6 != GameOption.ADVANCED_OPENGL) {
                    var1[var2] = var6;
                    var2++;
                }
            }

            this.list = new OptionPairWidget(this.field_22534, this.field_22535, this.field_22536, 32, this.field_22536 - 32, 25, var1);
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 200) {
                this.field_22534.options.save();
                this.field_22534.setScreen(this.parent);
            }
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        int var4 = this.options.guiScale;
        super.method_21926(var1, var2, var3);
        this.list.mouseClicked(var1, var2, var3);
        if (this.options.guiScale != var4) {
            Window var5 = new Window(this.field_22534.options, this.field_22534.width, this.field_22534.height);
            int var6 = var5.getWidth();
            int var7 = var5.getHeight();
            this.method_21929(this.field_22534, var6, var7);
        }
    }

    @Override
    protected void method_21935(int var1, int var2, int var3) {
        int var4 = this.options.guiScale;
        super.method_21935(var1, var2, var3);
        this.list.mouseReleased(var1, var2, var3);
        if (this.options.guiScale != var4) {
            Window var5 = new Window(this.field_22534.options, this.field_22534.width, this.field_22534.height);
            int var6 = var5.getWidth();
            int var7 = var5.getHeight();
            this.method_21929(this.field_22534, var6, var7);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.list.method_21897(var1, var2, var3);
        this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 5, 16777215);
        super.method_21925(var1, var2, var3);
    }
}

