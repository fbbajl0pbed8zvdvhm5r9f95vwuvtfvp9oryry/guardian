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
public class C_9241141 extends RealmsScreen {
    private final RealmsServer f_5202169;
    private final C_6161043 f_7158529;
    private RealmsEditBox f_6059561;
    private RealmsEditBox f_1043332;
    private RealmsButton f_6339100;
    private RealmsLabel f_7240753;

    public C_9241141(RealmsServer realmsServer, C_6161043 c_6161043) {
        this.f_5202169 = realmsServer;
        this.f_7158529 = c_6161043;
    }

    @Override
    public void tick() {
        if (this.f_6059561 != null) {
            this.f_6059561.tick();
        }

        if (this.f_1043332 != null) {
            this.f_1043332.tick();
        }
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.buttonsAdd(
            this.f_6339100 = new RealmsButton(0, this.width() / 2 - 100, this.height() / 4 + 120 + 17, 97, 20, getLocalizedString("mco.create.world")) {
                @Override
                public void onPress() {
                    C_9241141.this.m_7683336();
                }
            }
        );
        this.buttonsAdd(new RealmsButton(1, this.width() / 2 + 5, this.height() / 4 + 120 + 17, 95, 20, getLocalizedString("gui.cancel")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_9241141.this.f_7158529);
            }
        });
        this.f_6339100.active(false);
        this.f_6059561 = this.newEditBox(3, this.width() / 2 - 100, 65, 200, 20, getLocalizedString("mco.configure.world.name"));
        this.addWidget(this.f_6059561);
        this.focusOn(this.f_6059561);
        this.f_1043332 = this.newEditBox(4, this.width() / 2 - 100, 115, 200, 20, getLocalizedString("mco.configure.world.description"));
        this.addWidget(this.f_1043332);
        this.f_7240753 = new RealmsLabel(getLocalizedString("mco.selectServer.create"), this.width() / 2, 11, 16777215);
        this.addWidget(this.f_7240753);
        this.narrateLabels();
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public boolean charTyped(char c, int i) {
        this.f_6339100.active(this.m_3636489());
        return false;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        switch (i) {
            case 256:
                Realms.setScreen(this.f_7158529);
                return true;
            default:
                this.f_6339100.active(this.m_3636489());
                return false;
        }
    }

    private void m_7683336() {
        if (this.m_3636489()) {
            C_8069826 c_8069826 = new C_8069826(
                this.f_7158529,
                this.f_5202169,
                this.f_7158529.m_6127474(),
                getLocalizedString("mco.selectServer.create"),
                getLocalizedString("mco.create.world.subtitle"),
                10526880,
                getLocalizedString("mco.create.world.skip")
            );
            c_8069826.m_2821903(getLocalizedString("mco.create.world.reset.title"));
            C_2995418.C_9382110 c_9382110 = new C_2995418.C_9382110(this.f_5202169.f_4106262, this.f_6059561.getValue(), this.f_1043332.getValue(), c_8069826);
            C_9684604 c_9684604 = new C_9684604(this.f_7158529, c_9382110);
            c_9684604.m_6217948();
            Realms.setScreen(c_9684604);
        }
    }

    private boolean m_3636489() {
        return this.f_6059561.getValue() != null && !this.f_6059561.getValue().trim().isEmpty();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_7240753.render(this);
        this.drawString(getLocalizedString("mco.configure.world.name"), this.width() / 2 - 100, 52, 10526880);
        this.drawString(getLocalizedString("mco.configure.world.description"), this.width() / 2 - 100, 102, 10526880);
        if (this.f_6059561 != null) {
            this.f_6059561.render(i, j, f);
        }

        if (this.f_1043332 != null) {
            this.f_1043332.render(i, j, f);
        }

        super.render(i, j, f);
    }
}

