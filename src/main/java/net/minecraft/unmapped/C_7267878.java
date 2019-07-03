package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_7267878 extends Exception {
    public final int f_9810545;
    public final String f_9704001;
    public final int f_5778868;
    public final String f_1871784;

    public C_7267878(int i, String string, C_4098714 c_4098714) {
        super(string);
        this.f_9810545 = i;
        this.f_9704001 = string;
        this.f_5778868 = c_4098714.m_9652854();
        this.f_1871784 = c_4098714.m_1468200();
    }

    public C_7267878(int i, String string, int j, String string2) {
        super(string);
        this.f_9810545 = i;
        this.f_9704001 = string;
        this.f_5778868 = j;
        this.f_1871784 = string2;
    }

    @Override
    public String toString() {
        if (this.f_5778868 == -1) {
            return "Realms (" + this.f_9810545 + ") " + this.f_9704001;
        }

        String string = "mco.errorMessage." + this.f_5778868;
        String string2 = RealmsScreen.getLocalizedString(string);
        return (string2.equals(string) ? this.f_1871784 : string2) + " - " + this.f_5778868;
    }
}

