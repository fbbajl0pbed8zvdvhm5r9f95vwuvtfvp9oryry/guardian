package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsEditBox;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_59502072 extends RealmsScreen {
    private final C_09149518 f_16173836;
    private RealmsEditBox f_79451109;
    private RealmsEditBox f_16831796;
    private boolean f_98730596;
    private RealmsButton f_30181666;

    public C_59502072(C_09149518 c_09149518) {
        this.f_16173836 = c_09149518;
    }

    @Override
    public void m_39245299() {
        if (this.f_79451109 != null) {
            this.f_79451109.m_17235357();
            this.f_30181666.m_77707615(this.m_55314957());
        }

        if (this.f_16831796 != null) {
            this.f_16831796.m_17235357();
        }
    }

    @Override
    public void init() {
        this.m_32307124(true);
        if (!this.f_98730596) {
            this.f_98730596 = true;
            this.f_79451109 = this.m_25568068(3, this.getWidth() / 2 - 100, 65, 200, 20, m_05352511("mco.configure.world.name"));
            this.m_00099044(this.f_79451109);
            this.f_16831796 = this.m_25568068(4, this.getWidth() / 2 - 100, 115, 200, 20, m_05352511("mco.configure.world.description"));
        }

        this.addButton(
            this.f_30181666 = new RealmsButton(0, this.getWidth() / 2 - 100, this.getHeight() / 4 + 120 + 17, 97, 20, m_05352511("mco.create.world")) {
                @Override
                public void mouseClicked() {
                    C_59502072.this.m_82435474();
                }
            }
        );
        this.addButton(new RealmsButton(1, this.getWidth() / 2 + 5, this.getHeight() / 4 + 120 + 17, 95, 20, m_05352511("gui.cancel")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_59502072.this.f_16173836);
            }
        });
        this.f_30181666.m_77707615(this.m_55314957());
        this.m_74837724(this.f_79451109);
        this.m_74837724(this.f_16831796);
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public boolean m_19448828(char c, int i) {
        this.f_30181666.m_77707615(this.m_55314957());
        return false;
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        switch (i) {
            case 256:
                Realms.setScreen(this.f_16173836);
                return true;
            default:
                this.f_30181666.m_77707615(this.m_55314957());
                return false;
        }
    }

    private void m_82435474() {
        if (this.m_55314957()) {
            C_04226737.C_43879109 c_43879109 = new C_04226737.C_43879109(this.f_79451109.m_22283783(), this.f_16831796.m_22283783(), this.f_16173836);
            C_27571446 c_27571446 = new C_27571446(this.f_16173836, c_43879109);
            c_27571446.m_62318470();
            Realms.setScreen(c_27571446);
        }
    }

    private boolean m_55314957() {
        return this.f_79451109 != null && this.f_79451109.m_22283783() != null && !this.f_79451109.m_22283783().trim().isEmpty();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(m_05352511("mco.trial.title"), this.getWidth() / 2, 11, 16777215);
        this.m_77885516(m_05352511("mco.configure.world.name"), this.getWidth() / 2 - 100, 52, 10526880);
        this.m_77885516(m_05352511("mco.configure.world.description"), this.getWidth() / 2 - 100, 102, 10526880);
        if (this.f_79451109 != null) {
            this.f_79451109.m_87648692(i, j, f);
        }

        if (this.f_16831796 != null) {
            this.f_16831796.m_87648692(i, j, f);
        }

        super.render(i, j, f);
    }
}

