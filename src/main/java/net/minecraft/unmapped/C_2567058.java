package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_2567058 extends RealmsScreen {
    private final RealmsScreen f_1958893;
    private String f_7691098;
    private String f_7624162;

    public C_2567058(C_7267878 c_7267878, RealmsScreen realmsScreen) {
        this.f_1958893 = realmsScreen;
        this.m_9237490(c_7267878);
    }

    public C_2567058(String string, RealmsScreen realmsScreen) {
        this.f_1958893 = realmsScreen;
        this.m_9143497(string);
    }

    public C_2567058(String string, String string2, RealmsScreen realmsScreen) {
        this.f_1958893 = realmsScreen;
        this.m_6302902(string, string2);
    }

    private void m_9237490(C_7267878 c_7267878) {
        if (c_7267878.f_5778868 == -1) {
            this.f_7691098 = "An error occurred (" + c_7267878.f_9810545 + "):";
            this.f_7624162 = c_7267878.f_9704001;
        } else {
            this.f_7691098 = "Realms (" + c_7267878.f_5778868 + "):";
            String string = "mco.errorMessage." + c_7267878.f_5778868;
            String string2 = getLocalizedString(string);
            this.f_7624162 = string2.equals(string) ? c_7267878.f_1871784 : string2;
        }
    }

    private void m_9143497(String string) {
        this.f_7691098 = "An error occurred: ";
        this.f_7624162 = string;
    }

    private void m_6302902(String string, String string2) {
        this.f_7691098 = string;
        this.f_7624162 = string2;
    }

    @Override
    public void init() {
        Realms.narrateNow(this.f_7691098 + ": " + this.f_7624162);
        this.buttonsAdd(new RealmsButton(10, this.width() / 2 - 100, this.height() - 52, 200, 20, "Ok") {
            @Override
            public void onPress() {
                Realms.setScreen(C_2567058.this.f_1958893);
            }
        });
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.f_7691098, this.width() / 2, 80, 16777215);
        this.drawCenteredString(this.f_7624162, this.width() / 2, 100, 16711680);
        super.render(i, j, f);
    }
}

