package net.minecraft.unmapped;

import com.mojang.realmsclient.dto.RealmsServer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsEditBox;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_03518962 extends RealmsScreen {
    private static final Logger f_09365783 = LogManager.getLogger();
    private RealmsEditBox f_53088208;
    private final RealmsServer f_85761062;
    private final C_39102669 f_67409330;
    private final RealmsScreen f_26142050;
    private final int f_90867512 = 0;
    private final int f_98095986 = 1;
    private RealmsButton f_32819972;
    private final int f_72715051 = 2;
    private String f_72208651;
    private boolean f_66539703;

    public C_03518962(C_39102669 c_39102669, RealmsScreen realmsScreen, RealmsServer realmsServer) {
        this.f_67409330 = c_39102669;
        this.f_26142050 = realmsScreen;
        this.f_85761062 = realmsServer;
    }

    @Override
    public void m_39245299() {
        this.f_53088208.m_17235357();
    }

    @Override
    public void init() {
        this.m_32307124(true);
        this.addButton(
            this.f_32819972 = new RealmsButton(0, this.getWidth() / 2 - 100, C_98027579.m_11231687(10), m_05352511("mco.configure.world.buttons.invite")) {
                @Override
                public void mouseClicked() {
                    C_03518962.this.m_29090268();
                }
            }
        );
        this.addButton(new RealmsButton(1, this.getWidth() / 2 - 100, C_98027579.m_11231687(12), m_05352511("gui.cancel")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_03518962.this.f_26142050);
            }
        });
        this.f_53088208 = this.m_25568068(
            2, this.getWidth() / 2 - 100, C_98027579.m_11231687(2), 200, 20, m_05352511("mco.configure.world.invite.profile.name")
        );
        this.m_00099044(this.f_53088208);
        this.m_74837724(this.f_53088208);
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    private void m_29090268() {
        C_57614091 c_57614091 = C_57614091.m_16096503();
        if (this.f_53088208.m_22283783() != null && !this.f_53088208.m_22283783().isEmpty()) {
            try {
                RealmsServer realmsServer = c_57614091.m_03358905(this.f_85761062.f_78917313, this.f_53088208.m_22283783().trim());
                if (realmsServer != null) {
                    this.f_85761062.f_93419705 = realmsServer.f_93419705;
                    Realms.setScreen(new C_81114142(this.f_67409330, this.f_85761062));
                } else {
                    this.m_60714279(m_05352511("mco.configure.world.players.error"));
                }
            } catch (Exception exception) {
                f_09365783.error("Couldn't invite user");
                this.m_60714279(m_05352511("mco.configure.world.players.error"));
            }
        } else {
            this.m_60714279(m_05352511("mco.configure.world.players.error"));
        }
    }

    private void m_60714279(String string) {
        this.f_66539703 = true;
        this.f_72208651 = string;
        Realms.m_58352341(string);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_26142050);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.m_77885516(m_05352511("mco.configure.world.invite.profile.name"), this.getWidth() / 2 - 100, C_98027579.m_11231687(1), 10526880);
        if (this.f_66539703) {
            this.drawCenteredString(this.f_72208651, this.getWidth() / 2, C_98027579.m_11231687(5), 16711680);
        }

        this.f_53088208.m_87648692(i, j, f);
        super.render(i, j, f);
    }
}

