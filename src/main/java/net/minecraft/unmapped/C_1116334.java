package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsEditBox;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_1116334 extends RealmsScreen {
    private final C_8069826 f_7639184;
    private RealmsLabel f_1628705;
    private RealmsEditBox f_1822405;
    private Boolean f_4460412 = true;
    private Integer f_2807976 = 0;
    String[] f_2465847;
    private final int f_6590414 = 0;
    private final int f_7871364 = 1;
    private final int f_4122635 = 4;
    private RealmsButton f_6399944;
    private RealmsButton f_9661405;
    private RealmsButton f_1984533;
    private String f_8122319 = getLocalizedString("mco.backup.button.reset");

    public C_1116334(C_8069826 c_8069826) {
        this.f_7639184 = c_8069826;
    }

    public C_1116334(C_8069826 c_8069826, String string) {
        this(c_8069826);
        this.f_8122319 = string;
    }

    @Override
    public void tick() {
        this.f_1822405.tick();
        super.tick();
    }

    @Override
    public void init() {
        this.f_2465847 = new String[]{
            getLocalizedString("generator.default"),
            getLocalizedString("generator.flat"),
            getLocalizedString("generator.largeBiomes"),
            getLocalizedString("generator.amplified")
        };
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.buttonsAdd(new RealmsButton(0, this.width() / 2 + 8, C_5477698.m_8811248(12), 97, 20, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_1116334.this.f_7639184);
            }
        });
        this.buttonsAdd(this.f_6399944 = new RealmsButton(1, this.width() / 2 - 102, C_5477698.m_8811248(12), 97, 20, this.f_8122319) {
            @Override
            public void onPress() {
                C_1116334.this.m_8837444();
            }
        });
        this.f_1822405 = this.newEditBox(4, this.width() / 2 - 100, C_5477698.m_8811248(2), 200, 20, getLocalizedString("mco.reset.world.seed"));
        this.f_1822405.setMaxLength(32);
        this.f_1822405.setValue("");
        this.addWidget(this.f_1822405);
        this.focusOn(this.f_1822405);
        this.buttonsAdd(this.f_9661405 = new RealmsButton(2, this.width() / 2 - 102, C_5477698.m_8811248(4), 205, 20, this.m_3140428()) {
            @Override
            public void onPress() {
                C_1116334.this.f_2807976 = (C_1116334.this.f_2807976 + 1) % C_1116334.this.f_2465847.length;
                this.setMessage(C_1116334.this.m_3140428());
            }
        });
        this.buttonsAdd(this.f_1984533 = new RealmsButton(3, this.width() / 2 - 102, C_5477698.m_8811248(6) - 2, 205, 20, this.m_1664169()) {
            @Override
            public void onPress() {
                C_1116334.this.f_4460412 = !C_1116334.this.f_4460412;
                this.setMessage(C_1116334.this.m_1664169());
            }
        });
        this.f_1628705 = new RealmsLabel(getLocalizedString("mco.reset.world.generate"), this.width() / 2, 17, 16777215);
        this.addWidget(this.f_1628705);
        this.narrateLabels();
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_7639184);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    private void m_8837444() {
        this.f_7639184.m_2382308(new C_8069826.C_0913590(this.f_1822405.getValue(), this.f_2807976, this.f_4460412));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_1628705.render(this);
        this.drawString(getLocalizedString("mco.reset.world.seed"), this.width() / 2 - 100, C_5477698.m_8811248(1), 10526880);
        this.f_1822405.render(i, j, f);
        super.render(i, j, f);
    }

    private String m_3140428() {
        String string = getLocalizedString("selectWorld.mapType");
        return string + " " + this.f_2465847[this.f_2807976];
    }

    private String m_1664169() {
        return getLocalizedString("selectWorld.mapFeatures") + " " + getLocalizedString(this.f_4460412 ? "mco.configure.world.on" : "mco.configure.world.off");
    }
}

