package net.minecraft.unmapped;

public class C_4589341 {
    private final int f_7515920;
    private final int f_3887886;
    private final int f_3492381;
    private final int f_0329989;
    private final int f_9381588;
    private final int f_6046660;
    private int f_3337092;
    private int f_4989618;
    private int f_6945973;
    private boolean f_7314235;

    public C_4589341(int i, int j, int k, int l, int m, int n) {
        this.f_7515920 = i;
        this.f_3887886 = j;
        this.f_3492381 = k;
        this.f_0329989 = l;
        this.f_9381588 = m;
        this.f_6046660 = n;
    }

    public boolean m_4681456() {
        if (!this.f_7314235) {
            this.f_3337092 = this.f_7515920;
            this.f_4989618 = this.f_3887886;
            this.f_6945973 = this.f_3492381;
            this.f_7314235 = true;
            return true;
        }

        if (this.f_3337092 == this.f_0329989 && this.f_4989618 == this.f_9381588 && this.f_6945973 == this.f_6046660) {
            return false;
        }

        if (this.f_3337092 < this.f_0329989) {
            this.f_3337092++;
        } else if (this.f_4989618 < this.f_9381588) {
            this.f_3337092 = this.f_7515920;
            this.f_4989618++;
        } else if (this.f_6945973 < this.f_6046660) {
            this.f_3337092 = this.f_7515920;
            this.f_4989618 = this.f_3887886;
            this.f_6945973++;
        }

        return true;
    }

    public int m_0557017() {
        return this.f_3337092;
    }

    public int m_8887246() {
        return this.f_4989618;
    }

    public int m_9170752() {
        return this.f_6945973;
    }

    public int m_4502427() {
        int i = 0;
        if (this.f_3337092 == this.f_7515920 || this.f_3337092 == this.f_0329989) {
            i++;
        }

        if (this.f_4989618 == this.f_3887886 || this.f_4989618 == this.f_9381588) {
            i++;
        }

        if (this.f_6945973 == this.f_3492381 || this.f_6945973 == this.f_6046660) {
            i++;
        }

        return i;
    }
}

