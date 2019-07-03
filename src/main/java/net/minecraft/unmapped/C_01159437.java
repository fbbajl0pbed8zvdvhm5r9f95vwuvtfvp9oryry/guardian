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
public class C_01159437 extends RealmsScreen {
    private static final Logger f_32811529 = LogManager.getLogger();
    private final RealmsScreen f_63919382;
    private final C_09149518 f_84130332;
    private final RealmsServer f_28697674;
    private RealmsButton f_46142742;
    private boolean f_92138906;
    private final String f_60324624 = "https://minecraft.net/realms/terms";

    public C_01159437(RealmsScreen realmsScreen, C_09149518 c_09149518, RealmsServer realmsServer) {
        this.f_63919382 = realmsScreen;
        this.f_84130332 = c_09149518;
        this.f_28697674 = realmsServer;
    }

    @Override
    public void init() {
        this.m_32307124(true);
        int i = this.getWidth() / 4;
        int j = this.getWidth() / 4 - 2;
        int k = this.getWidth() / 2 + 4;
        this.addButton(this.f_46142742 = new RealmsButton(1, i, C_98027579.m_11231687(12), j, 20, m_05352511("mco.terms.buttons.agree")) {
            @Override
            public void mouseClicked() {
                C_01159437.this.m_96572640();
            }
        });
        this.addButton(new RealmsButton(2, k, C_98027579.m_11231687(12), j, 20, m_05352511("mco.terms.buttons.disagree")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_01159437.this.f_63919382);
            }
        });
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_63919382);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    private void m_96572640() {
        C_57614091 c_57614091 = C_57614091.m_16096503();

        try {
            c_57614091.m_83575163();
            C_27571446 c_27571446 = new C_27571446(
                this.f_63919382, new C_04226737.C_87250214(this.f_84130332, this.f_63919382, this.f_28697674, new ReentrantLock())
            );
            c_27571446.m_62318470();
            Realms.setScreen(c_27571446);
        } catch (C_83700169 c_83700169) {
            f_32811529.error("Couldn't agree to TOS");
        }
    }

    @Override
    public boolean m_10802945(double d, double e, int i) {
        if (this.f_92138906) {
            Realms.m_73134060("https://minecraft.net/realms/terms");
            C_87704077.m_92527118("https://minecraft.net/realms/terms");
            return true;
        } else {
            return super.m_10802945(d, e, i);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(m_05352511("mco.terms.title"), this.getWidth() / 2, 17, 16777215);
        this.m_77885516(m_05352511("mco.terms.sentence.1"), this.getWidth() / 2 - 120, C_98027579.m_11231687(5), 16777215);
        int k = this.m_60030915(m_05352511("mco.terms.sentence.1"));
        int l = this.getWidth() / 2 - 121 + k;
        int m = C_98027579.m_11231687(5);
        int n = l + this.m_60030915("mco.terms.sentence.2") + 1;
        int o = m + 1 + this.getFontHeight();
        if (l <= i && i <= n && m <= j && j <= o) {
            this.f_92138906 = true;
            this.m_77885516(" " + m_05352511("mco.terms.sentence.2"), this.getWidth() / 2 - 120 + k, C_98027579.m_11231687(5), 7107012);
        } else {
            this.f_92138906 = false;
            this.m_77885516(" " + m_05352511("mco.terms.sentence.2"), this.getWidth() / 2 - 120 + k, C_98027579.m_11231687(5), 3368635);
        }

        super.render(i, j, f);
    }
}

