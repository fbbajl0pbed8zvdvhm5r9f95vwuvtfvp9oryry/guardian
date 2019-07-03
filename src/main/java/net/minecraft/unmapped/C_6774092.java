package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_6774092 extends RealmsScreen {
    private final RealmsScreen f_9694852;
    private final boolean f_4475562;

    public C_6774092(RealmsScreen realmsScreen, boolean bl) {
        this.f_9694852 = realmsScreen;
        this.f_4475562 = bl;
    }

    @Override
    public void init() {
        this.buttonsAdd(new RealmsButton(0, this.width() / 2 - 100, C_5477698.m_8811248(12), getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_6774092.this.f_9694852);
            }
        });
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        String string = getLocalizedString(this.f_4475562 ? "mco.client.outdated.title" : "mco.client.incompatible.title");
        this.drawCenteredString(string, this.width() / 2, C_5477698.m_8811248(3), 16711680);
        int k = this.f_4475562 ? 2 : 3;

        for (int l = 0; l < k; l++) {
            String string2 = getLocalizedString((this.f_4475562 ? "mco.client.outdated.msg.line" : "mco.client.incompatible.msg.line") + (l + 1));
            this.drawCenteredString(string2, this.width() / 2, C_5477698.m_8811248(5) + l * 12, 16777215);
        }

        super.render(i, j, f);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i != 257 && i != 335 && i != 256) {
            return super.keyPressed(i, j, k);
        }

        Realms.setScreen(this.f_9694852);
        return true;
    }
}

