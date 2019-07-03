package net.minecraft.unmapped;

import com.mojang.realmsclient.dto.RealmsServer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsEditBox;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_64449604 extends RealmsScreen {
    private final C_39102669 f_08109748;
    private final RealmsServer f_89451297;
    private final int f_19244387 = 212;
    private RealmsButton f_68005408;
    private RealmsEditBox f_71413509;
    private RealmsEditBox f_64167541;
    private RealmsLabel f_67717340;

    public C_64449604(C_39102669 c_39102669, RealmsServer realmsServer) {
        this.f_08109748 = c_39102669;
        this.f_89451297 = realmsServer;
    }

    @Override
    public void m_39245299() {
        this.f_64167541.m_17235357();
        this.f_71413509.m_17235357();
        this.f_68005408.m_77707615(this.f_64167541.m_22283783() != null && !this.f_64167541.m_22283783().trim().isEmpty());
    }

    @Override
    public void init() {
        this.m_32307124(true);
        int i = this.getWidth() / 2 - 106;
        this.addButton(this.f_68005408 = new RealmsButton(1, i - 2, C_98027579.m_11231687(12), 106, 20, m_05352511("mco.configure.world.buttons.done")) {
            @Override
            public void mouseClicked() {
                C_64449604.this.m_24594222();
            }
        });
        this.addButton(new RealmsButton(0, this.getWidth() / 2 + 2, C_98027579.m_11231687(12), 106, 20, m_05352511("gui.cancel")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_64449604.this.f_08109748);
            }
        });
        this.addButton(
            new RealmsButton(
                5,
                this.getWidth() / 2 - 53,
                C_98027579.m_11231687(0),
                106,
                20,
                m_05352511(
                    this.f_89451297.f_79840634.equals(RealmsServer.C_72251616.OPEN) ? "mco.configure.world.buttons.close" : "mco.configure.world.buttons.open"
                )
            ) {
                @Override
                public void mouseClicked() {
                    if (C_64449604.this.f_89451297.f_79840634.equals(RealmsServer.C_72251616.OPEN)) {
                        String string = RealmsScreen.m_05352511("mco.configure.world.close.question.line1");
                        String string2 = RealmsScreen.m_05352511("mco.configure.world.close.question.line2");
                        Realms.setScreen(new C_45790653(C_64449604.this, C_45790653.C_57785477.INFO, string, string2, true, 5));
                    } else {
                        C_64449604.this.f_08109748.m_81703621(false, C_64449604.this);
                    }
                }
            }
        );
        this.f_64167541 = this.m_25568068(2, i, C_98027579.m_11231687(4), 212, 20, m_05352511("mco.configure.world.name"));
        this.f_64167541.m_70711619(32);
        if (this.f_89451297.m_20517215() != null) {
            this.f_64167541.m_37067744(this.f_89451297.m_20517215());
        }

        this.m_74837724(this.f_64167541);
        this.m_00099044(this.f_64167541);
        this.f_71413509 = this.m_25568068(3, i, C_98027579.m_11231687(8), 212, 20, m_05352511("mco.configure.world.description"));
        this.f_71413509.m_70711619(32);
        if (this.f_89451297.m_28769412() != null) {
            this.f_71413509.m_37067744(this.f_89451297.m_28769412());
        }

        this.m_74837724(this.f_71413509);
        this.m_74837724(this.f_67717340 = new RealmsLabel(m_05352511("mco.configure.world.settings.title"), this.getWidth() / 2, 17, 16777215));
        this.m_45729157();
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public void m_81123431(boolean bl, int i) {
        switch (i) {
            case 5:
                if (bl) {
                    this.f_08109748.m_25874106(this);
                } else {
                    Realms.setScreen(this);
                }
        }
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        switch (i) {
            case 256:
                Realms.setScreen(this.f_08109748);
                return true;
            default:
                return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_67717340.m_75175693(this);
        this.m_77885516(m_05352511("mco.configure.world.name"), this.getWidth() / 2 - 106, C_98027579.m_11231687(3), 10526880);
        this.m_77885516(m_05352511("mco.configure.world.description"), this.getWidth() / 2 - 106, C_98027579.m_11231687(7), 10526880);
        this.f_64167541.m_87648692(i, j, f);
        this.f_71413509.m_87648692(i, j, f);
        super.render(i, j, f);
    }

    public void m_24594222() {
        this.f_08109748.m_28342755(this.f_64167541.m_22283783(), this.f_71413509.m_22283783());
    }
}

