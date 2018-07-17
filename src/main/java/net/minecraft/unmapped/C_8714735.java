package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class C_8714735 extends Screen {
    private final Screen f_3124449;
    protected C_8714735.C_9488014 f_0697107;
    protected String f_9079110;
    private final String f_9497534;
    private final List<String> f_3612793 = Lists.newArrayList();
    protected String f_6349446;
    protected String f_5611906;
    protected String f_6598797;

    public C_8714735(Screen screen, C_8714735.C_9488014 c_9488014, String string, String string2) {
        this.f_3124449 = screen;
        this.f_0697107 = c_9488014;
        this.f_9079110 = string;
        this.f_9497534 = string2;
        this.f_6349446 = I18n.translate("selectWorld.backupJoinConfirmButton");
        this.f_5611906 = I18n.translate("selectWorld.backupJoinSkipButton");
        this.f_6598797 = I18n.translate("gui.cancel");
    }

    @Override
    protected void init() {
        super.init();
        this.f_3612793.clear();
        this.f_3612793.addAll(this.textRenderer.split(this.f_9497534, this.width - 50));
        this.addButton(new OptionButtonWidget(0, this.width / 2 - 155, 100 + (this.f_3612793.size() + 1) * this.textRenderer.fontHeight, this.f_6349446) {
            @Override
            public void click(double d, double e) {
                C_8714735.this.f_0697107.proceed(true);
            }
        });
        this.addButton(
            new OptionButtonWidget(1, this.width / 2 - 155 + 160, 100 + (this.f_3612793.size() + 1) * this.textRenderer.fontHeight, this.f_5611906) {
                @Override
                public void click(double d, double e) {
                    C_8714735.this.f_0697107.proceed(false);
                }
            }
        );
        this.addButton(
            new ButtonWidget(1, this.width / 2 - 155 + 80, 124 + (this.f_3612793.size() + 1) * this.textRenderer.fontHeight, 150, 20, this.f_6598797) {
                @Override
                public void click(double d, double e) {
                    C_8714735.this.minecraft.openScreen(C_8714735.this.f_3124449);
                }
            }
        );
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_9079110, this.width / 2, 70, 16777215);
        int k = 90;

        for (String string : this.f_3612793) {
            this.drawCenteredString(this.textRenderer, string, this.width / 2, k, 16777215);
            k += this.textRenderer.fontHeight;
        }

        super.render(i, j, f);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.minecraft.openScreen(this.f_3124449);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Environment(EnvType.CLIENT)
    public interface C_9488014 {
        void proceed(boolean bl);
    }
}

