package net.minecraft.unmapped;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_20733252 extends RealmsScreen {
    private final RealmsScreen f_86309765;

    public C_20733252(RealmsScreen realmsScreen) {
        this.f_86309765 = realmsScreen;
    }

    @Override
    public void init() {
        Realms.m_58352341(m_05352511("mco.account.privacyinfo"));
        String string = m_05352511("mco.account.update");
        String string2 = m_05352511("gui.back");
        int i = Math.max(this.m_60030915(string), this.m_60030915(string2)) + 30;
        String string3 = m_05352511("mco.account.privacy.info");
        int j = (int)(this.m_60030915(string3) * 1.2);
        this.addButton(new RealmsButton(1, this.getWidth() / 2 - j / 2, C_98027579.m_11231687(11), j, 20, string3) {
            @Override
            public void mouseClicked() {
                C_87704077.m_92527118("https://minecraft.net/privacy/gdpr/");
            }
        });
        this.addButton(new RealmsButton(1, this.getWidth() / 2 - (i + 5), C_98027579.m_11231687(13), i, 20, string) {
            @Override
            public void mouseClicked() {
                C_87704077.m_92527118("https://minecraft.net/update-account");
            }
        });
        this.addButton(new RealmsButton(0, this.getWidth() / 2 + 5, C_98027579.m_11231687(13), i, 20, string2) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_20733252.this.f_86309765);
            }
        });
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
    }

    @Override
    public boolean m_10802945(double d, double e, int i) {
        return super.m_10802945(d, e, i);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        List<String> list = this.m_35979977("mco.account.privacyinfo", (int)Math.round(this.getWidth() * 0.9));
        int k = 15;

        for (String string : list) {
            this.drawCenteredString(string, this.getWidth() / 2, k, 16777215);
            k += 15;
        }

        super.render(i, j, f);
    }
}

