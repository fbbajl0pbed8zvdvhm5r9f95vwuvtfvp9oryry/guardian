public class fx {
    private final fy a;
    private final fv b;

    public fx(fy var1, fv var2) {
        this.a = var1;
        this.b = var2;
    }

    public fy a() {
        return this.a;
    }

    public fv b() {
        return this.b;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            fx var2 = (fx)var1;
            if (this.a != var2.a) {
                return false;
            } else {
                return this.b != null ? this.b.equals(var2.b) : var2.b == null;
            }
        } else {
            return false;
        }
    }

    @Override
    public String toString() {
        return "HoverEvent{action=" + this.a + ", value='" + this.b + '\'' + '}';
    }

    @Override
    public int hashCode() {
        int var1 = this.a.hashCode();
        return 31 * var1 + (this.b != null ? this.b.hashCode() : 0);
    }
}

