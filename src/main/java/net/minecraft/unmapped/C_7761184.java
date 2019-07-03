package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.AbstractRealmsButton;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_7761184 extends RealmsScreen {
    protected RealmsScreen f_4563849;
    protected String f_7699967;
    private final String f_4207315;
    protected String f_9658916;
    protected String f_2726639;
    protected int f_4653731;
    private int f_0174882;

    public C_7761184(RealmsScreen realmsScreen, String string, String string2, int i) {
        this.f_4563849 = realmsScreen;
        this.f_7699967 = string;
        this.f_4207315 = string2;
        this.f_4653731 = i;
        this.f_9658916 = getLocalizedString("gui.yes");
        this.f_2726639 = getLocalizedString("gui.no");
    }

    @Override
    public void init() {
        this.buttonsAdd(new RealmsButton(0, this.width() / 2 - 105, C_5477698.m_8811248(9), 100, 20, this.f_9658916) {
            @Override
            public void onPress() {
                C_7761184.this.f_4563849.confirmResult(true, C_7761184.this.f_4653731);
            }
        });
        this.buttonsAdd(new RealmsButton(1, this.width() / 2 + 5, C_5477698.m_8811248(9), 100, 20, this.f_2726639) {
            @Override
            public void onPress() {
                C_7761184.this.f_4563849.confirmResult(false, C_7761184.this.f_4653731);
            }
        });
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.f_7699967, this.width() / 2, C_5477698.m_8811248(3), 16777215);
        this.drawCenteredString(this.f_4207315, this.width() / 2, C_5477698.m_8811248(5), 16777215);
        super.render(i, j, f);
    }

    @Override
    public void tick() {
        super.tick();
        if (--this.f_0174882 == 0) {
            for (AbstractRealmsButton<?> abstractRealmsButton : this.buttons()) {
                abstractRealmsButton.active(true);
            }
        }
    }
}

