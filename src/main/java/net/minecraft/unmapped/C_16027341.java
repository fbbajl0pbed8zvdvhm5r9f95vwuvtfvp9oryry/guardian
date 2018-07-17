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
public class C_16027341 extends Screen {
    private final Screen f_56211093;
    protected C_16027341.C_54400413 f_84060129;
    protected String f_59979020;
    private final String f_26200851;
    private final List<String> f_49425290 = Lists.newArrayList();
    protected String f_21069017;
    protected String f_72866777;
    protected String f_37369468;

    public C_16027341(Screen screen, C_16027341.C_54400413 c_54400413, String string, String string2) {
        this.f_56211093 = screen;
        this.f_84060129 = c_54400413;
        this.f_59979020 = string;
        this.f_26200851 = string2;
        this.f_21069017 = I18n.translate("selectWorld.backupJoinConfirmButton");
        this.f_72866777 = I18n.translate("selectWorld.backupJoinSkipButton");
        this.f_37369468 = I18n.translate("gui.cancel");
    }

    @Override
    protected void init() {
        super.init();
        this.f_49425290.clear();
        this.f_49425290.addAll(this.textRenderer.split(this.f_26200851, this.width - 50));
        this.addButton(new OptionButtonWidget(0, this.width / 2 - 155, 100 + (this.f_49425290.size() + 1) * this.textRenderer.fontHeight, this.f_21069017) {
            @Override
            public void click(double d, double e) {
                C_16027341.this.f_84060129.m_39395317(true);
            }
        });
        this.addButton(
            new OptionButtonWidget(1, this.width / 2 - 155 + 160, 100 + (this.f_49425290.size() + 1) * this.textRenderer.fontHeight, this.f_72866777) {
                @Override
                public void click(double d, double e) {
                    C_16027341.this.f_84060129.m_39395317(false);
                }
            }
        );
        this.addButton(
            new ButtonWidget(1, this.width / 2 - 155 + 80, 124 + (this.f_49425290.size() + 1) * this.textRenderer.fontHeight, 150, 20, this.f_37369468) {
                @Override
                public void click(double d, double e) {
                    C_16027341.this.minecraft.openScreen(C_16027341.this.f_56211093);
                }
            }
        );
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_59979020, this.width / 2, 70, 16777215);
        int k = 90;

        for (String string : this.f_49425290) {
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
            this.minecraft.openScreen(this.f_56211093);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Environment(EnvType.CLIENT)
    public interface C_54400413 {
        void m_39395317(boolean bl);
    }
}

