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
public class C_49173144 extends RealmsScreen {
    private final RealmsServer f_24771879;
    private final C_09149518 f_55553079;
    private RealmsEditBox f_43414750;
    private RealmsEditBox f_07234063;
    private RealmsButton f_58948906;
    private RealmsLabel f_18843278;

    public C_49173144(RealmsServer realmsServer, C_09149518 c_09149518) {
        this.f_24771879 = realmsServer;
        this.f_55553079 = c_09149518;
    }

    @Override
    public void m_39245299() {
        if (this.f_43414750 != null) {
            this.f_43414750.m_17235357();
        }

        if (this.f_07234063 != null) {
            this.f_07234063.m_17235357();
        }
    }

    @Override
    public void init() {
        this.m_32307124(true);
        this.addButton(
            this.f_58948906 = new RealmsButton(0, this.getWidth() / 2 - 100, this.getHeight() / 4 + 120 + 17, 97, 20, m_05352511("mco.create.world")) {
                @Override
                public void mouseClicked() {
                    C_49173144.this.m_82203831();
                }
            }
        );
        this.addButton(new RealmsButton(1, this.getWidth() / 2 + 5, this.getHeight() / 4 + 120 + 17, 95, 20, m_05352511("gui.cancel")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_49173144.this.f_55553079);
            }
        });
        this.f_58948906.m_77707615(false);
        this.f_43414750 = this.m_25568068(3, this.getWidth() / 2 - 100, 65, 200, 20, m_05352511("mco.configure.world.name"));
        this.m_74837724(this.f_43414750);
        this.m_00099044(this.f_43414750);
        this.f_07234063 = this.m_25568068(4, this.getWidth() / 2 - 100, 115, 200, 20, m_05352511("mco.configure.world.description"));
        this.m_74837724(this.f_07234063);
        this.f_18843278 = new RealmsLabel(m_05352511("mco.selectServer.create"), this.getWidth() / 2, 11, 16777215);
        this.m_74837724(this.f_18843278);
        this.m_45729157();
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public boolean m_19448828(char c, int i) {
        this.f_58948906.m_77707615(this.m_03310105());
        return false;
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        switch (i) {
            case 256:
                Realms.setScreen(this.f_55553079);
                return true;
            default:
                this.f_58948906.m_77707615(this.m_03310105());
                return false;
        }
    }

    private void m_82203831() {
        if (this.m_03310105()) {
            C_68188649 c_68188649 = new C_68188649(
                this.f_55553079,
                this.f_24771879,
                this.f_55553079.m_77815676(),
                m_05352511("mco.selectServer.create"),
                m_05352511("mco.create.world.subtitle"),
                10526880,
                m_05352511("mco.create.world.skip")
            );
            c_68188649.m_01911347(m_05352511("mco.create.world.reset.title"));
            C_04226737.C_61568377 c_61568377 = new C_04226737.C_61568377(
                this.f_24771879.f_78917313, this.f_43414750.m_22283783(), this.f_07234063.m_22283783(), c_68188649
            );
            C_27571446 c_27571446 = new C_27571446(this.f_55553079, c_61568377);
            c_27571446.m_62318470();
            Realms.setScreen(c_27571446);
        }
    }

    private boolean m_03310105() {
        return this.f_43414750.m_22283783() != null && !this.f_43414750.m_22283783().trim().isEmpty();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_18843278.m_75175693(this);
        this.m_77885516(m_05352511("mco.configure.world.name"), this.getWidth() / 2 - 100, 52, 10526880);
        this.m_77885516(m_05352511("mco.configure.world.description"), this.getWidth() / 2 - 100, 102, 10526880);
        if (this.f_43414750 != null) {
            this.f_43414750.m_87648692(i, j, f);
        }

        if (this.f_07234063 != null) {
            this.f_07234063.m_87648692(i, j, f);
        }

        super.render(i, j, f);
    }
}

