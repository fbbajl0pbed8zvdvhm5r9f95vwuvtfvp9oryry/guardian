package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_30988517 extends RealmsScreen {
    private final RealmsScreen f_91276144;
    private final boolean f_15249423;

    public C_30988517(RealmsScreen realmsScreen, boolean bl) {
        this.f_91276144 = realmsScreen;
        this.f_15249423 = bl;
    }

    @Override
    public void init() {
        this.addButton(new RealmsButton(0, this.getWidth() / 2 - 100, C_98027579.m_11231687(12), m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_30988517.this.f_91276144);
            }
        });
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        String string = m_05352511(this.f_15249423 ? "mco.client.outdated.title" : "mco.client.incompatible.title");
        this.drawCenteredString(string, this.getWidth() / 2, C_98027579.m_11231687(3), 16711680);
        int k = this.f_15249423 ? 2 : 3;

        for (int l = 0; l < k; l++) {
            String string2 = m_05352511((this.f_15249423 ? "mco.client.outdated.msg.line" : "mco.client.incompatible.msg.line") + (l + 1));
            this.drawCenteredString(string2, this.getWidth() / 2, C_98027579.m_11231687(5) + l * 12, 16777215);
        }

        super.render(i, j, f);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i != 257 && i != 335 && i != 256) {
            return super.m_56852870(i, j, k);
        }

        Realms.setScreen(this.f_91276144);
        return true;
    }
}

