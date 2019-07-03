package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_16896441 extends RealmsScreen {
    private final RealmsScreen f_94653852;
    private String f_07796020;
    private String f_78843318;

    public C_16896441(C_83700169 c_83700169, RealmsScreen realmsScreen) {
        this.f_94653852 = realmsScreen;
        this.m_70450216(c_83700169);
    }

    public C_16896441(String string, RealmsScreen realmsScreen) {
        this.f_94653852 = realmsScreen;
        this.m_29326514(string);
    }

    public C_16896441(String string, String string2, RealmsScreen realmsScreen) {
        this.f_94653852 = realmsScreen;
        this.m_54385373(string, string2);
    }

    private void m_70450216(C_83700169 c_83700169) {
        if (c_83700169.f_70979527 == -1) {
            this.f_07796020 = "An error occurred (" + c_83700169.f_44940031 + "):";
            this.f_78843318 = c_83700169.f_58586905;
        } else {
            this.f_07796020 = "Realms (" + c_83700169.f_70979527 + "):";
            String string = "mco.errorMessage." + c_83700169.f_70979527;
            String string2 = m_05352511(string);
            this.f_78843318 = string2.equals(string) ? c_83700169.f_16073733 : string2;
        }
    }

    private void m_29326514(String string) {
        this.f_07796020 = "An error occurred: ";
        this.f_78843318 = string;
    }

    private void m_54385373(String string, String string2) {
        this.f_07796020 = string;
        this.f_78843318 = string2;
    }

    @Override
    public void init() {
        Realms.m_58352341(this.f_07796020 + ": " + this.f_78843318);
        this.addButton(new RealmsButton(10, this.getWidth() / 2 - 100, this.getHeight() - 52, 200, 20, "Ok") {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_16896441.this.f_94653852);
            }
        });
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.f_07796020, this.getWidth() / 2, 80, 16777215);
        this.drawCenteredString(this.f_78843318, this.getWidth() / 2, 100, 16711680);
        super.render(i, j, f);
    }
}

