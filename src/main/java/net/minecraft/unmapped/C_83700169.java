package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_83700169 extends Exception {
    public final int f_44940031;
    public final String f_58586905;
    public final int f_70979527;
    public final String f_16073733;

    public C_83700169(int i, String string, C_84403597 c_84403597) {
        super(string);
        this.f_44940031 = i;
        this.f_58586905 = string;
        this.f_70979527 = c_84403597.m_43749723();
        this.f_16073733 = c_84403597.m_76631351();
    }

    public C_83700169(int i, String string, int j, String string2) {
        super(string);
        this.f_44940031 = i;
        this.f_58586905 = string;
        this.f_70979527 = j;
        this.f_16073733 = string2;
    }

    @Override
    public String toString() {
        if (this.f_70979527 == -1) {
            return "Realms (" + this.f_44940031 + ") " + this.f_58586905;
        }

        String string = "mco.errorMessage." + this.f_70979527;
        String string2 = RealmsScreen.m_05352511(string);
        return (string2.equals(string) ? this.f_16073733 : string2) + " - " + this.f_70979527;
    }
}

