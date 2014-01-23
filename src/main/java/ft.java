public class ft {
    private final fu a;
    private final String b;

    public ft(fu var1, String var2) {
        this.a = var1;
        this.b = var2;
    }

    public fu a() {
        return this.a;
    }

    public String b() {
        return this.b;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            ft var2 = (ft)var1;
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
        return "ClickEvent{action=" + this.a + ", value='" + this.b + '\'' + '}';
    }

    @Override
    public int hashCode() {
        int var1 = this.a.hashCode();
        return 31 * var1 + (this.b != null ? this.b.hashCode() : 0);
    }
}

