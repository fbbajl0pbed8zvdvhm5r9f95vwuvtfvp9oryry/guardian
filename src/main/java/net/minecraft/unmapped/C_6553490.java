package net.minecraft.unmapped;

import com.mojang.realmsclient.dto.RealmsServer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsEditBox;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_6553490 extends RealmsScreen {
    private static final Logger f_5631246 = LogManager.getLogger();
    private RealmsEditBox f_5880136;
    private final RealmsServer f_8976348;
    private final C_0177623 f_0323715;
    private final RealmsScreen f_5807919;
    private final int f_0893024 = 0;
    private final int f_8068537 = 1;
    private RealmsButton f_3481312;
    private final int f_1526395 = 2;
    private String f_8857338;
    private boolean f_3699793;

    public C_6553490(C_0177623 c_0177623, RealmsScreen realmsScreen, RealmsServer realmsServer) {
        this.f_0323715 = c_0177623;
        this.f_5807919 = realmsScreen;
        this.f_8976348 = realmsServer;
    }

    @Override
    public void tick() {
        this.f_5880136.tick();
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.buttonsAdd(
            this.f_3481312 = new RealmsButton(0, this.width() / 2 - 100, C_5477698.m_8811248(10), getLocalizedString("mco.configure.world.buttons.invite")) {
                @Override
                public void onPress() {
                    C_6553490.this.m_9205369();
                }
            }
        );
        this.buttonsAdd(new RealmsButton(1, this.width() / 2 - 100, C_5477698.m_8811248(12), getLocalizedString("gui.cancel")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_6553490.this.f_5807919);
            }
        });
        this.f_5880136 = this.newEditBox(
            2, this.width() / 2 - 100, C_5477698.m_8811248(2), 200, 20, getLocalizedString("mco.configure.world.invite.profile.name")
        );
        this.focusOn(this.f_5880136);
        this.addWidget(this.f_5880136);
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    private void m_9205369() {
        C_5868496 c_5868496 = C_5868496.m_9436733();
        if (this.f_5880136.getValue() != null && !this.f_5880136.getValue().isEmpty()) {
            try {
                RealmsServer realmsServer = c_5868496.m_4327814(this.f_8976348.f_4106262, this.f_5880136.getValue().trim());
                if (realmsServer != null) {
                    this.f_8976348.players = realmsServer.players;
                    Realms.setScreen(new C_6148377(this.f_0323715, this.f_8976348));
                } else {
                    this.m_8689450(getLocalizedString("mco.configure.world.players.error"));
                }
            } catch (Exception exception) {
                f_5631246.error("Couldn't invite user");
                this.m_8689450(getLocalizedString("mco.configure.world.players.error"));
            }
        } else {
            this.m_8689450(getLocalizedString("mco.configure.world.players.error"));
        }
    }

    private void m_8689450(String string) {
        this.f_3699793 = true;
        this.f_8857338 = string;
        Realms.narrateNow(string);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_5807919);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawString(getLocalizedString("mco.configure.world.invite.profile.name"), this.width() / 2 - 100, C_5477698.m_8811248(1), 10526880);
        if (this.f_3699793) {
            this.drawCenteredString(this.f_8857338, this.width() / 2, C_5477698.m_8811248(5), 16711680);
        }

        this.f_5880136.render(i, j, f);
        super.render(i, j, f);
    }
}

