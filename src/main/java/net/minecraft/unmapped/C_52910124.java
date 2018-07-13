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
public class C_52910124 extends Screen {
    private final Runnable f_65307484;
    protected final Text f_66881245;
    protected final Text f_47675616;
    private final List<String> f_98062308 = Lists.newArrayList();
    protected String f_82497030;
    private int f_27965760;

    public C_52910124(Runnable runnable, Text text, Text text2) {
        this(runnable, text, text2, "gui.back");
    }

    public C_52910124(Runnable runnable, Text text, Text text2, String string) {
        this.f_65307484 = runnable;
        this.f_66881245 = text;
        this.f_47675616 = text2;
        this.f_82497030 = I18n.translate(string);
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 6 + 168, this.f_82497030) {
            @Override
            public void click(double d, double e) {
                C_52910124.this.f_65307484.run();
            }
        });
        this.f_98062308.clear();
        this.f_98062308.addAll(this.textRenderer.split(this.f_47675616.getFormattedString(), this.width - 50));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_66881245.getFormattedString(), this.width / 2, 70, 16777215);
        int k = 90;

        for (String string : this.f_98062308) {
            this.drawCenteredString(this.textRenderer, string, this.width / 2, k, 16777215);
            k += this.textRenderer.fontHeight;
        }

        super.render(i, j, f);
    }

    @Override
    public void tick() {
        super.tick();
        if (--this.f_27965760 == 0) {
            for (ButtonWidget buttonWidget : this.buttons) {
                buttonWidget.active = true;
            }
        }
    }
}

