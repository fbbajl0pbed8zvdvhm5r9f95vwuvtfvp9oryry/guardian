package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsConfirmResultListener;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_3837996 extends RealmsScreen {
    private final C_3837996.C_5246861 f_1943027;
    private final String f_1928096;
    private final String f_0597330;
    protected final RealmsConfirmResultListener f_6881841;
    protected final String f_8260529;
    protected final String f_0596584;
    private final String f_0854509;
    protected final int f_3335621;
    private final boolean f_6975735;

    public C_3837996(RealmsConfirmResultListener realmsConfirmResultListener, C_3837996.C_5246861 c_5246861, String string, String string2, boolean bl, int i) {
        this.f_6881841 = realmsConfirmResultListener;
        this.f_3335621 = i;
        this.f_1943027 = c_5246861;
        this.f_1928096 = string;
        this.f_0597330 = string2;
        this.f_6975735 = bl;
        this.f_8260529 = getLocalizedString("gui.yes");
        this.f_0596584 = getLocalizedString("gui.no");
        this.f_0854509 = getLocalizedString("mco.gui.ok");
    }

    @Override
    public void init() {
        Realms.narrateNow(this.f_1943027.f_0391712, this.f_1928096, this.f_0597330);
        if (this.f_6975735) {
            this.buttonsAdd(new RealmsButton(0, this.width() / 2 - 105, C_5477698.m_8811248(8), 100, 20, this.f_8260529) {
                @Override
                public void onPress() {
                    C_3837996.this.f_6881841.confirmResult(true, C_3837996.this.f_3335621);
                }
            });
            this.buttonsAdd(new RealmsButton(1, this.width() / 2 + 5, C_5477698.m_8811248(8), 100, 20, this.f_0596584) {
                @Override
                public void onPress() {
                    C_3837996.this.f_6881841.confirmResult(false, C_3837996.this.f_3335621);
                }
            });
        } else {
            this.buttonsAdd(new RealmsButton(0, this.width() / 2 - 50, C_5477698.m_8811248(8), 100, 20, this.f_0854509) {
                @Override
                public void onPress() {
                    C_3837996.this.f_6881841.confirmResult(true, C_3837996.this.f_3335621);
                }
            });
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.f_6881841.confirmResult(false, this.f_3335621);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.f_1943027.f_0391712, this.width() / 2, C_5477698.m_8811248(2), this.f_1943027.f_9207031);
        this.drawCenteredString(this.f_1928096, this.width() / 2, C_5477698.m_8811248(4), 16777215);
        this.drawCenteredString(this.f_0597330, this.width() / 2, C_5477698.m_8811248(6), 16777215);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    public enum C_5246861 {
        f_5227490("Warning!", 16711680),
        f_4400093("Info!", 8226750);

        public final int f_9207031;
        public final String f_0391712;

        C_5246861(String string, int i) {
            this.f_0391712 = string;
            this.f_9207031 = i;
        }
    }
}

