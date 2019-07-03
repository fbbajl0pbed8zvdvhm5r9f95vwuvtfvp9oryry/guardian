package net.minecraft.unmapped;

import com.mojang.realmsclient.dto.RealmsServer;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_2978502 extends RealmsScreen {
    private static final Logger f_1520477 = LogManager.getLogger();
    private final RealmsScreen f_5458230;
    private final C_6161043 f_9204976;
    private final RealmsServer f_2497748;
    private RealmsButton f_5009658;
    private boolean f_9115259;
    private final String f_6662027 = "https://minecraft.net/realms/terms";

    public C_2978502(RealmsScreen realmsScreen, C_6161043 c_6161043, RealmsServer realmsServer) {
        this.f_5458230 = realmsScreen;
        this.f_9204976 = c_6161043;
        this.f_2497748 = realmsServer;
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        int i = this.width() / 4;
        int j = this.width() / 4 - 2;
        int k = this.width() / 2 + 4;
        this.buttonsAdd(this.f_5009658 = new RealmsButton(1, i, C_5477698.m_8811248(12), j, 20, getLocalizedString("mco.terms.buttons.agree")) {
            @Override
            public void onPress() {
                C_2978502.this.m_3052046();
            }
        });
        this.buttonsAdd(new RealmsButton(2, k, C_5477698.m_8811248(12), j, 20, getLocalizedString("mco.terms.buttons.disagree")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_2978502.this.f_5458230);
            }
        });
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_5458230);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    private void m_3052046() {
        C_5868496 c_5868496 = C_5868496.m_9436733();

        try {
            c_5868496.m_3179917();
            C_9684604 c_9684604 = new C_9684604(this.f_5458230, new C_2995418.C_1980755(this.f_9204976, this.f_5458230, this.f_2497748, new ReentrantLock()));
            c_9684604.m_6217948();
            Realms.setScreen(c_9684604);
        } catch (C_7267878 c_7267878) {
            f_1520477.error("Couldn't agree to TOS");
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.f_9115259) {
            Realms.setClipboard("https://minecraft.net/realms/terms");
            C_1506493.m_6906201("https://minecraft.net/realms/terms");
            return true;
        } else {
            return super.mouseClicked(d, e, i);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(getLocalizedString("mco.terms.title"), this.width() / 2, 17, 16777215);
        this.drawString(getLocalizedString("mco.terms.sentence.1"), this.width() / 2 - 120, C_5477698.m_8811248(5), 16777215);
        int k = this.fontWidth(getLocalizedString("mco.terms.sentence.1"));
        int l = this.width() / 2 - 121 + k;
        int m = C_5477698.m_8811248(5);
        int n = l + this.fontWidth("mco.terms.sentence.2") + 1;
        int o = m + 1 + this.fontLineHeight();
        if (l <= i && i <= n && m <= j && j <= o) {
            this.f_9115259 = true;
            this.drawString(" " + getLocalizedString("mco.terms.sentence.2"), this.width() / 2 - 120 + k, C_5477698.m_8811248(5), 7107012);
        } else {
            this.f_9115259 = false;
            this.drawString(" " + getLocalizedString("mco.terms.sentence.2"), this.width() / 2 - 120 + k, C_5477698.m_8811248(5), 3368635);
        }

        super.render(i, j, f);
    }
}

