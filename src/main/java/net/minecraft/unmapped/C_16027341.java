package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class C_16027341 extends Screen {
    private final Screen f_56211093;
    protected final C_16027341.C_54400413 f_00698740;
    private final Text f_26200851;
    private final List<String> f_49425290 = Lists.newArrayList();
    protected final String f_21069017;
    protected final String f_72866777;
    protected final String f_37369468;

    public C_16027341(Screen screen, C_16027341.C_54400413 c_54400413, Text text, Text text2) {
        super(text);
        this.f_56211093 = screen;
        this.f_00698740 = c_54400413;
        this.f_26200851 = text2;
        this.f_21069017 = I18n.translate("selectWorld.backupJoinConfirmButton");
        this.f_72866777 = I18n.translate("selectWorld.backupJoinSkipButton");
        this.f_37369468 = I18n.translate("gui.cancel");
    }

    @Override
    protected void init() {
        super.init();
        this.f_49425290.clear();
        this.f_49425290.addAll(this.textRenderer.split(this.f_26200851.getFormattedString(), this.width - 50));
        this.addButton(
            new C_01559903(
                this.width / 2 - 155, 100 + (this.f_49425290.size() + 1) * 9, 150, 20, this.f_21069017, c_01559903 -> this.f_00698740.m_39395317(true)
            )
        );
        this.addButton(
            new C_01559903(
                this.width / 2 - 155 + 160, 100 + (this.f_49425290.size() + 1) * 9, 150, 20, this.f_72866777, c_01559903 -> this.f_00698740.m_39395317(false)
            )
        );
        this.addButton(
            new C_01559903(
                this.width / 2 - 155 + 80,
                124 + (this.f_49425290.size() + 1) * 9,
                150,
                20,
                this.f_37369468,
                c_01559903 -> this.minecraft.openScreen(this.f_56211093)
            )
        );
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 70, 16777215);
        int k = 90;

        for (String string : this.f_49425290) {
            this.drawCenteredString(this.textRenderer, string, this.width / 2, k, 16777215);
            k += 9;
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

