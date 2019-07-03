package net.minecraft.unmapped;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_1030476 {
    private final char[] f_4559030;
    private int f_4453621;
    private final Runnable f_9778480;

    public C_1030476(char[] cs, Runnable runnable) {
        this.f_9778480 = runnable;
        if (cs.length < 1) {
            throw new IllegalArgumentException("Must have at least one char");
        }

        this.f_4559030 = cs;
        this.f_4453621 = 0;
    }

    public boolean m_9794185(char c) {
        if (c == this.f_4559030[this.f_4453621]) {
            this.f_4453621++;
            if (this.f_4453621 == this.f_4559030.length) {
                this.m_6984287();
                this.f_9778480.run();
                return true;
            } else {
                return false;
            }
        } else {
            this.m_6984287();
            return false;
        }
    }

    public void m_6984287() {
        this.f_4453621 = 0;
    }

    @Override
    public String toString() {
        return "KeyCombo{chars=" + Arrays.toString(this.f_4559030) + ", matchIndex=" + this.f_4453621 + '}';
    }
}

