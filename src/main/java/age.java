public enum age {
    a,
    b,
    c,
    d,
    e,
    f,
    g,
    h,
    i,
    j,
    k;

    public boolean a(adm var1) {
        if (this == a) {
            return true;
        }

        if (this == j && var1.p()) {
            return true;
        }

        if (var1 instanceof abm) {
            if (this == b) {
                return true;
            } else {
                abm var2 = (abm)var1;
                if (var2.b == 0) {
                    return this == f;
                } else if (var2.b == 2) {
                    return this == d;
                } else if (var2.b == 1) {
                    return this == e;
                } else {
                    return var2.b == 3 ? this == c : false;
                }
            }
        } else if (var1 instanceof aer) {
            return this == g;
        } else if (var1 instanceof acr) {
            return this == h;
        } else if (var1 instanceof abx) {
            return this == k;
        } else {
            return var1 instanceof adg ? this == i : false;
        }
    }
}

