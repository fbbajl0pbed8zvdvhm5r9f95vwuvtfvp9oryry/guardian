import com.google.common.base.Objects;

public class du implements Comparable {
    public static final du b = new du(0, 0, 0);
    protected final int c;
    protected final int d;
    protected final int e;

    public du(int var1, int var2, int var3) {
        this.c = var1;
        this.d = var2;
        this.e = var3;
    }

    public du(double var1, double var3, double var5) {
        this(py.c(var1), py.c(var3), py.c(var5));
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            du var2 = (du)var1;
            if (this.c != var2.c) {
                return false;
            } else {
                return this.d != var2.d ? false : this.e == var2.e;
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return (this.d + this.e * 31) * 31 + this.c;
    }

    public int c(du var1) {
        if (this.d == var1.d) {
            return this.e == var1.e ? this.c - var1.c : this.e - var1.e;
        } else {
            return this.d - var1.d;
        }
    }

    public int n() {
        return this.c;
    }

    public int o() {
        return this.d;
    }

    public int p() {
        return this.e;
    }

    public double c(double var1, double var3, double var5) {
        double var7 = this.c - var1;
        double var9 = this.d - var3;
        double var11 = this.e - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    public double d(double var1, double var3, double var5) {
        double var7 = this.c + 0.5 - var1;
        double var9 = this.d + 0.5 - var3;
        double var11 = this.e + 0.5 - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    public double e(du var1) {
        return this.c(var1.c, var1.d, var1.e);
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this).add("x", this.c).add("y", this.d).add("z", this.e).toString();
    }
}

