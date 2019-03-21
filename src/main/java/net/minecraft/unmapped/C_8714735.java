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
    private final List<String> f_3612793 = Lists.newArrayList();
    protected final String f_6349446;
    protected final String f_5611906;
    protected final String f_6598797;

    public C_8714735(Screen screen, C_8714735.C_9488014 c_9488014, Text text, Text text2) {
        super(text);
        this.f_3124449 = screen;
        this.f_7194624 = c_9488014;
        this.f_9497534 = text2;
        this.f_6349446 = I18n.translate("selectWorld.backupJoinConfirmButton");
        this.f_5611906 = I18n.translate("selectWorld.backupJoinSkipButton");
        this.f_6598797 = I18n.translate("gui.cancel");
    }

    @Override
    protected void init() {
        super.init();
        this.f_3612793.clear();
        this.f_3612793.addAll(this.font.split(this.f_9497534.getFormattedString(), this.width - 50));
        this.addButton(
            new C_0818095(this.width / 2 - 155, 100 + (this.f_3612793.size() + 1) * 9, 150, 20, this.f_6349446, c_0818095 -> this.f_7194624.proceed(true))
        );
        this.addButton(
            new C_0818095(
                this.width / 2 - 155 + 160, 100 + (this.f_3612793.size() + 1) * 9, 150, 20, this.f_5611906, c_0818095 -> this.f_7194624.proceed(false)
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 - 155 + 80,
                124 + (this.f_3612793.size() + 1) * 9,
                150,
                20,
                this.f_6598797,
                c_0818095 -> this.minecraft.openScreen(this.f_3124449)
            )
        );
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 70, 16777215);
        int k = 90;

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
        void proceed(boolean bl);
    }
}

