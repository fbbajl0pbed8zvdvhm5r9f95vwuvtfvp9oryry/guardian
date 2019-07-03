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
public class C_8465661 extends RealmsScreen {
    private final C_0177623 f_6760373;
    private final RealmsServer f_4562360;
    private final int f_6859795 = 212;
    private RealmsButton f_4082966;
    private RealmsEditBox f_4706475;
    private RealmsEditBox f_9185246;
    private RealmsLabel f_6162952;

    public C_8465661(C_0177623 c_0177623, RealmsServer realmsServer) {
        this.f_6760373 = c_0177623;
        this.f_4562360 = realmsServer;
    }

    @Override
    public void tick() {
        this.f_9185246.tick();
        this.f_4706475.tick();
        this.f_4082966.active(this.f_9185246.getValue() != null && !this.f_9185246.getValue().trim().isEmpty());
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        int i = this.width() / 2 - 106;
        this.buttonsAdd(this.f_4082966 = new RealmsButton(1, i - 2, C_5477698.m_8811248(12), 106, 20, getLocalizedString("mco.configure.world.buttons.done")) {
            @Override
            public void onPress() {
                C_8465661.this.m_4031768();
            }
        });
        this.buttonsAdd(new RealmsButton(0, this.width() / 2 + 2, C_5477698.m_8811248(12), 106, 20, getLocalizedString("gui.cancel")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_8465661.this.f_6760373);
            }
        });
        this.buttonsAdd(
            new RealmsButton(
                5,
                this.width() / 2 - 53,
                C_5477698.m_8811248(0),
                106,
                20,
                getLocalizedString(
                    this.f_4562360.state.equals(RealmsServer.b.f_1078129) ? "mco.configure.world.buttons.close" : "mco.configure.world.buttons.open"
                )
            ) {
                @Override
                public void onPress() {
                    if (C_8465661.this.f_4562360.state.equals(RealmsServer.b.f_1078129)) {
                        String string = RealmsScreen.getLocalizedString("mco.configure.world.close.question.line1");
                        String string2 = RealmsScreen.getLocalizedString("mco.configure.world.close.question.line2");
                        Realms.setScreen(new C_3837996(C_8465661.this, C_3837996.C_5246861.f_4400093, string, string2, true, 5));
                    } else {
                        C_8465661.this.f_6760373.m_6739000(false, C_8465661.this);
                    }
                }
            }
        );
        this.f_9185246 = this.newEditBox(2, i, C_5477698.m_8811248(4), 212, 20, getLocalizedString("mco.configure.world.name"));
        this.f_9185246.setMaxLength(32);
        if (this.f_4562360.getName() != null) {
            this.f_9185246.setValue(this.f_4562360.getName());
        }

        this.addWidget(this.f_9185246);
        this.focusOn(this.f_9185246);
        this.f_4706475 = this.newEditBox(3, i, C_5477698.m_8811248(8), 212, 20, getLocalizedString("mco.configure.world.description"));
        this.f_4706475.setMaxLength(32);
        if (this.f_4562360.getDescription() != null) {
            this.f_4706475.setValue(this.f_4562360.getDescription());
        }

        this.addWidget(this.f_4706475);
        this.addWidget(this.f_6162952 = new RealmsLabel(getLocalizedString("mco.configure.world.settings.title"), this.width() / 2, 17, 16777215));
        this.narrateLabels();
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        switch (i) {
            case 5:
                if (bl) {
                    this.f_6760373.m_7083068(this);
                } else {
                    Realms.setScreen(this);
                }
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        switch (i) {
            case 256:
                Realms.setScreen(this.f_6760373);
                return true;
            default:
                return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_6162952.render(this);
        this.drawString(getLocalizedString("mco.configure.world.name"), this.width() / 2 - 106, C_5477698.m_8811248(3), 10526880);
        this.drawString(getLocalizedString("mco.configure.world.description"), this.width() / 2 - 106, C_5477698.m_8811248(7), 10526880);
        this.f_9185246.render(i, j, f);
        this.f_4706475.render(i, j, f);
        super.render(i, j, f);
    }

    public void m_4031768() {
        this.f_6760373.m_4372961(this.f_9185246.getValue(), this.f_4706475.getValue());
    }
}

