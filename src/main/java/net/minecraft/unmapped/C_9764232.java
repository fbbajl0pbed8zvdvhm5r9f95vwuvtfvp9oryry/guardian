package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class C_9764232 extends Screen {
    private final Runnable f_2747065;
    protected final Text f_3269878;
    protected final Text f_7730990;
    private final List<String> f_5022935 = Lists.newArrayList();
    protected String f_4185907;
    private int f_2959518;

    public C_9764232(Runnable runnable, Text text, Text text2) {
        this(runnable, text, text2, "gui.back");
    }

    public C_9764232(Runnable runnable, Text text, Text text2, String string) {
        this.f_2747065 = runnable;
        this.f_3269878 = text;
        this.f_7730990 = text2;
        this.f_4185907 = I18n.translate(string);
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 6 + 168, this.f_4185907) {
            @Override
            public void click(double d, double e) {
                C_9764232.this.f_2747065.run();
            }
        });
        this.f_5022935.clear();
        this.f_5022935.addAll(this.textRenderer.split(this.f_7730990.getFormattedString(), this.width - 50));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_3269878.getFormattedString(), this.width / 2, 70, 16777215);
        int k = 90;

        for (String string : this.f_5022935) {
            this.drawCenteredString(this.textRenderer, string, this.width / 2, k, 16777215);
            k += this.textRenderer.fontHeight;
        }

        super.render(i, j, f);
    }

    @Override
    public void tick() {
        super.tick();
        if (--this.f_2959518 == 0) {
            for (ButtonWidget buttonWidget : this.buttons) {
                buttonWidget.active = true;
            }
        }
    }
}

