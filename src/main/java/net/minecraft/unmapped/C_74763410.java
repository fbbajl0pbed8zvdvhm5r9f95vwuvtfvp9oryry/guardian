package net.minecraft.unmapped;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_74763410 {
    private final char[] f_11370158;
    private int f_34282494;
    private final Runnable f_67933507;

    public C_74763410(char[] cs, Runnable runnable) {
        this.f_67933507 = runnable;
        if (cs.length < 1) {
            throw new IllegalArgumentException("Must have at least one char");
        }

        this.f_11370158 = cs;
        this.f_34282494 = 0;
    }

    public boolean m_84649705(char c) {
        if (c == this.f_11370158[this.f_34282494]) {
            this.f_34282494++;
            if (this.f_34282494 == this.f_11370158.length) {
                this.m_89662259();
                this.f_67933507.run();
                return true;
            } else {
                return false;
            }
        } else {
            this.m_89662259();
            return false;
        }
    }

    public void m_89662259() {
        this.f_34282494 = 0;
    }

    @Override
    public String toString() {
        return "KeyCombo{chars=" + Arrays.toString(this.f_11370158) + ", matchIndex=" + this.f_34282494 + '}';
    }
}

