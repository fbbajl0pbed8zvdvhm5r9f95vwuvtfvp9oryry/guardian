package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class C_8714735 extends Screen {
    private final Screen f_3124449;
    protected final C_8714735.C_9488014 f_7194624;
    private final Text f_9497534;
    private final boolean f_6620168;
    private final List<String> f_3612793 = Lists.newArrayList();
    private final String f_4227058;
    private final String f_6349446;
    private final String f_5611906;
    private final String f_6598797;
    private C_2660294 f_5266151;

    public C_8714735(Screen screen, C_8714735.C_9488014 c_9488014, Text text, Text text2, boolean bl) {
        super(text);
        this.f_3124449 = screen;
        this.f_7194624 = c_9488014;
        this.f_9497534 = text2;
        this.f_6620168 = bl;
        this.f_4227058 = I18n.translate("selectWorld.backupEraseCache");
        this.f_6349446 = I18n.translate("selectWorld.backupJoinConfirmButton");
        this.f_5611906 = I18n.translate("selectWorld.backupJoinSkipButton");
        this.f_6598797 = I18n.translate("gui.cancel");
    }

    @Override
    protected void init() {
        super.init();
        this.f_3612793.clear();
        this.f_3612793.addAll(this.font.split(this.f_9497534.getFormattedString(), this.width - 50));
        int i = (this.f_3612793.size() + 1) * 9;
        this.addButton(
            new C_0818095(this.width / 2 - 155, 100 + i, 150, 20, this.f_6349446, c_0818095 -> this.f_7194624.proceed(true, this.f_5266151.m_8549275()))
        );
        this.addButton(
            new C_0818095(this.width / 2 - 155 + 160, 100 + i, 150, 20, this.f_5611906, c_0818095 -> this.f_7194624.proceed(false, this.f_5266151.m_8549275()))
        );
        this.addButton(new C_0818095(this.width / 2 - 155 + 80, 124 + i, 150, 20, this.f_6598797, c_0818095 -> this.minecraft.openScreen(this.f_3124449)));
        this.f_5266151 = new C_2660294(this.width / 2 - 155 + 80, 76 + i, 150, 20, this.f_4227058, false);
        if (this.f_6620168) {
            this.addButton(this.f_5266151);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 50, 16777215);
        int k = 70;

        for (String string : this.f_3612793) {
            this.drawCenteredString(this.font, string, this.width / 2, k, 16777215);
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
            this.minecraft.openScreen(this.f_3124449);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Environment(EnvType.CLIENT)
    public interface C_9488014 {
        void proceed(boolean bl, boolean bl2);
    }
}

