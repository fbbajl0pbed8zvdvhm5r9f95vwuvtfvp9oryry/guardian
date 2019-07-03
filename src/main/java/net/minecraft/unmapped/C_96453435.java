package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsEditBox;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_96453435 extends RealmsScreen {
    private final C_68188649 f_94157744;
    private RealmsLabel f_47769306;
    private RealmsEditBox f_95846913;
    private Boolean f_35979113 = true;
    private Integer f_08809440 = 0;
    String[] f_35358872;
    private final int f_15635918 = 0;
    private final int f_33737124 = 1;
    private final int f_42109564 = 4;
    private RealmsButton f_57421974;
    private RealmsButton f_86243879;
    private RealmsButton f_59397672;
    private String f_18948272 = m_05352511("mco.backup.button.reset");

    public C_96453435(C_68188649 c_68188649) {
        this.f_94157744 = c_68188649;
    }

    public C_96453435(C_68188649 c_68188649, String string) {
        this(c_68188649);
        this.f_18948272 = string;
    }

    @Override
    public void m_39245299() {
        this.f_95846913.m_17235357();
        super.m_39245299();
    }

    @Override
    public void init() {
        this.f_35358872 = new String[]{
            m_05352511("generator.default"), m_05352511("generator.flat"), m_05352511("generator.largeBiomes"), m_05352511("generator.amplified")
        };
        this.m_32307124(true);
        this.addButton(new RealmsButton(0, this.getWidth() / 2 + 8, C_98027579.m_11231687(12), 97, 20, m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_96453435.this.f_94157744);
            }
        });
        this.addButton(this.f_57421974 = new RealmsButton(1, this.getWidth() / 2 - 102, C_98027579.m_11231687(12), 97, 20, this.f_18948272) {
            @Override
            public void mouseClicked() {
                C_96453435.this.m_30493563();
            }
        });
        this.f_95846913 = this.m_25568068(4, this.getWidth() / 2 - 100, C_98027579.m_11231687(2), 200, 20, m_05352511("mco.reset.world.seed"));
        this.f_95846913.m_70711619(32);
        this.f_95846913.m_37067744("");
        this.m_74837724(this.f_95846913);
        this.m_00099044(this.f_95846913);
        this.addButton(this.f_86243879 = new RealmsButton(2, this.getWidth() / 2 - 102, C_98027579.m_11231687(4), 205, 20, this.m_65731471()) {
            @Override
            public void mouseClicked() {
                C_96453435.this.f_08809440 = (C_96453435.this.f_08809440 + 1) % C_96453435.this.f_35358872.length;
                this.m_81866445(C_96453435.this.m_65731471());
            }
        });
        this.addButton(this.f_59397672 = new RealmsButton(3, this.getWidth() / 2 - 102, C_98027579.m_11231687(6) - 2, 205, 20, this.m_77312891()) {
            @Override
            public void mouseClicked() {
                C_96453435.this.f_35979113 = !C_96453435.this.f_35979113;
                this.m_81866445(C_96453435.this.m_77312891());
            }
        });
        this.f_47769306 = new RealmsLabel(m_05352511("mco.reset.world.generate"), this.getWidth() / 2, 17, 16777215);
        this.m_74837724(this.f_47769306);
        this.m_45729157();
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_94157744);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    private void m_30493563() {
        this.f_94157744.m_74920274(new C_68188649.C_99577639(this.f_95846913.m_22283783(), this.f_08809440, this.f_35979113));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_47769306.m_75175693(this);
        this.m_77885516(m_05352511("mco.reset.world.seed"), this.getWidth() / 2 - 100, C_98027579.m_11231687(1), 10526880);
        this.f_95846913.m_87648692(i, j, f);
        super.render(i, j, f);
    }

    private String m_65731471() {
        String string = m_05352511("selectWorld.mapType");
        return string + " " + this.f_35358872[this.f_08809440];
    }

    private String m_77312891() {
        return m_05352511("selectWorld.mapFeatures") + " " + m_05352511(this.f_35979113 ? "mco.configure.world.on" : "mco.configure.world.off");
    }
}

