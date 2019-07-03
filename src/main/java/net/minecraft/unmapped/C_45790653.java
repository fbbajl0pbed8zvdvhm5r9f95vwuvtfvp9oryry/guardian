package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsConfirmResultListener;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_45790653 extends RealmsScreen {
    private final C_45790653.C_57785477 f_78693752;
    private final String f_52645369;
    private final String f_72269742;
    protected final RealmsConfirmResultListener f_42601500;
    protected final String f_09252716;
    protected final String f_54891849;
    private final String f_15542492;
    protected final int f_99817763;
    private final boolean f_96924043;

    public C_45790653(
        RealmsConfirmResultListener realmsConfirmResultListener, C_45790653.C_57785477 c_57785477, String string, String string2, boolean bl, int i
    ) {
        this.f_42601500 = realmsConfirmResultListener;
        this.f_99817763 = i;
        this.f_78693752 = c_57785477;
        this.f_52645369 = string;
        this.f_72269742 = string2;
        this.f_96924043 = bl;
        this.f_09252716 = m_05352511("gui.yes");
        this.f_54891849 = m_05352511("gui.no");
        this.f_15542492 = m_05352511("mco.gui.ok");
    }

    @Override
    public void init() {
        Realms.m_48214290(this.f_78693752.f_85219312, this.f_52645369, this.f_72269742);
        if (this.f_96924043) {
            this.addButton(new RealmsButton(0, this.getWidth() / 2 - 105, C_98027579.m_11231687(8), 100, 20, this.f_09252716) {
                @Override
                public void mouseClicked() {
                    C_45790653.this.f_42601500.m_81123431(true, C_45790653.this.f_99817763);
                }
            });
            this.addButton(new RealmsButton(1, this.getWidth() / 2 + 5, C_98027579.m_11231687(8), 100, 20, this.f_54891849) {
                @Override
                public void mouseClicked() {
                    C_45790653.this.f_42601500.m_81123431(false, C_45790653.this.f_99817763);
                }
            });
        } else {
            this.addButton(new RealmsButton(0, this.getWidth() / 2 - 50, C_98027579.m_11231687(8), 100, 20, this.f_15542492) {
                @Override
                public void mouseClicked() {
                    C_45790653.this.f_42601500.m_81123431(true, C_45790653.this.f_99817763);
                }
            });
        }
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            this.f_42601500.m_81123431(false, this.f_99817763);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.f_78693752.f_85219312, this.getWidth() / 2, C_98027579.m_11231687(2), this.f_78693752.f_26570245);
        this.drawCenteredString(this.f_52645369, this.getWidth() / 2, C_98027579.m_11231687(4), 16777215);
        this.drawCenteredString(this.f_72269742, this.getWidth() / 2, C_98027579.m_11231687(6), 16777215);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    public enum C_57785477 {
        WARNING("Warning!", 16711680),
        INFO("Info!", 8226750);

        public final int f_26570245;
        public final String f_85219312;

        C_57785477(String string, int i) {
            this.f_85219312 = string;
            this.f_26570245 = i;
        }
    }
}

