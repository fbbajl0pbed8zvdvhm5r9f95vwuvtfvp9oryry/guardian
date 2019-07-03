package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.AbstractRealmsButton;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_83821680 extends RealmsScreen {
    protected RealmsScreen f_28976580;
    protected String f_60882403;
    private final String f_24678746;
    protected String f_33903458;
    protected String f_11388327;
    protected int f_88807738;
    private int f_51962921;

    public C_83821680(RealmsScreen realmsScreen, String string, String string2, int i) {
        this.f_28976580 = realmsScreen;
        this.f_60882403 = string;
        this.f_24678746 = string2;
        this.f_88807738 = i;
        this.f_33903458 = m_05352511("gui.yes");
        this.f_11388327 = m_05352511("gui.no");
    }

    @Override
    public void init() {
        this.addButton(new RealmsButton(0, this.getWidth() / 2 - 105, C_98027579.m_11231687(9), 100, 20, this.f_33903458) {
            @Override
            public void mouseClicked() {
                C_83821680.this.f_28976580.m_81123431(true, C_83821680.this.f_88807738);
            }
        });
        this.addButton(new RealmsButton(1, this.getWidth() / 2 + 5, C_98027579.m_11231687(9), 100, 20, this.f_11388327) {
            @Override
            public void mouseClicked() {
                C_83821680.this.f_28976580.m_81123431(false, C_83821680.this.f_88807738);
            }
        });
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.f_60882403, this.getWidth() / 2, C_98027579.m_11231687(3), 16777215);
        this.drawCenteredString(this.f_24678746, this.getWidth() / 2, C_98027579.m_11231687(5), 16777215);
        super.render(i, j, f);
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
        if (--this.f_51962921 == 0) {
            for (AbstractRealmsButton<?> abstractRealmsButton : this.m_87325516()) {
                abstractRealmsButton.m_77707615(true);
            }
        }
    }
}

