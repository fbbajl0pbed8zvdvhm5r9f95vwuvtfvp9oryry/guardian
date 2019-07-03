package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsEditBox;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_5180506 extends RealmsScreen {
    private final C_6161043 f_7244929;
    private RealmsEditBox f_6499984;
    private RealmsEditBox f_2922734;
    private boolean f_7760202;
    private RealmsButton f_7261040;

    public C_5180506(C_6161043 c_6161043) {
        this.f_7244929 = c_6161043;
    }

    @Override
    public void tick() {
        if (this.f_6499984 != null) {
            this.f_6499984.tick();
            this.f_7261040.active(this.m_9923085());
        }

        if (this.f_2922734 != null) {
            this.f_2922734.tick();
        }
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        if (!this.f_7760202) {
            this.f_7760202 = true;
            this.f_6499984 = this.newEditBox(3, this.width() / 2 - 100, 65, 200, 20, getLocalizedString("mco.configure.world.name"));
            this.focusOn(this.f_6499984);
            this.f_2922734 = this.newEditBox(4, this.width() / 2 - 100, 115, 200, 20, getLocalizedString("mco.configure.world.description"));
        }

        this.buttonsAdd(
            this.f_7261040 = new RealmsButton(0, this.width() / 2 - 100, this.height() / 4 + 120 + 17, 97, 20, getLocalizedString("mco.create.world")) {
                @Override
                public void onPress() {
                    C_5180506.this.m_0716844();
                }
            }
        );
        this.buttonsAdd(new RealmsButton(1, this.width() / 2 + 5, this.height() / 4 + 120 + 17, 95, 20, getLocalizedString("gui.cancel")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_5180506.this.f_7244929);
            }
        });
        this.f_7261040.active(this.m_9923085());
        this.addWidget(this.f_6499984);
        this.addWidget(this.f_2922734);
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public boolean charTyped(char c, int i) {
        this.f_7261040.active(this.m_9923085());
        return false;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        switch (i) {
            case 256:
                Realms.setScreen(this.f_7244929);
                return true;
            default:
                this.f_7261040.active(this.m_9923085());
                return false;
        }
    }

    private void m_0716844() {
        if (this.m_9923085()) {
            C_2995418.C_4575537 c_4575537 = new C_2995418.C_4575537(this.f_6499984.getValue(), this.f_2922734.getValue(), this.f_7244929);
            C_9684604 c_9684604 = new C_9684604(this.f_7244929, c_4575537);
            c_9684604.m_6217948();
            Realms.setScreen(c_9684604);
        }
    }

    private boolean m_9923085() {
        return this.f_6499984 != null && this.f_6499984.getValue() != null && !this.f_6499984.getValue().trim().isEmpty();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(getLocalizedString("mco.trial.title"), this.width() / 2, 11, 16777215);
        this.drawString(getLocalizedString("mco.configure.world.name"), this.width() / 2 - 100, 52, 10526880);
        this.drawString(getLocalizedString("mco.configure.world.description"), this.width() / 2 - 100, 102, 10526880);
        if (this.f_6499984 != null) {
            this.f_6499984.render(i, j, f);
        }

        if (this.f_2922734 != null) {
            this.f_2922734.render(i, j, f);
        }

        super.render(i, j, f);
    }
}

