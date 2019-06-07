package net.minecraft.unmapped;

public class C_29205863 {
    private final int f_36756632;
    private final int f_37800407;
    private final int f_53492809;
    private final int f_24212769;
    private final int f_50221177;
    private final int f_40847008;
    private int f_91492167;
    private int f_11935230;
    private int f_02825721;
    private boolean f_58821425;

    public C_29205863(int i, int j, int k, int l, int m, int n) {
        this.f_36756632 = i;
        this.f_37800407 = j;
        this.f_53492809 = k;
        this.f_24212769 = l;
        this.f_50221177 = m;
        this.f_40847008 = n;
    }

    public boolean m_97468855() {
        if (!this.f_58821425) {
            this.f_91492167 = this.f_36756632;
            this.f_11935230 = this.f_37800407;
            this.f_02825721 = this.f_53492809;
            this.f_58821425 = true;
            return true;
        }

        if (this.f_91492167 == this.f_24212769 && this.f_11935230 == this.f_50221177 && this.f_02825721 == this.f_40847008) {
            return false;
        }

        if (this.f_91492167 < this.f_24212769) {
            this.f_91492167++;
        } else if (this.f_11935230 < this.f_50221177) {
            this.f_91492167 = this.f_36756632;
            this.f_11935230++;
        } else if (this.f_02825721 < this.f_40847008) {
            this.f_91492167 = this.f_36756632;
            this.f_11935230 = this.f_37800407;
            this.f_02825721++;
        }

        return true;
    }

    public int m_72083341() {
        return this.f_91492167;
    }

    public int m_20020161() {
        return this.f_11935230;
    }

    public int m_44636086() {
        return this.f_02825721;
    }

    public int m_87302669() {
        int i = 0;
        if (this.f_91492167 == this.f_36756632 || this.f_91492167 == this.f_24212769) {
            i++;
        }

        if (this.f_11935230 == this.f_37800407 || this.f_11935230 == this.f_50221177) {
            i++;
        }

        if (this.f_02825721 == this.f_53492809 || this.f_02825721 == this.f_40847008) {
            i++;
        }

        return i;
    }
}

