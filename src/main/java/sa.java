public enum sa {
    a,
    b,
    c,
    d,
    e,
    f;

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public int a(double var1) {
        double var3 = var1 - (py.c(var1) + 0.5);
        switch (this) {
            case a:
                return (var3 < 0.0 ? !(var3 < -0.3125) : !(var3 < 0.3125)) ? py.c(var1 * 32.0) : py.f(var1 * 32.0);
            case b:
                if (var3 < 0.0 ? !(var3 < -0.3125) : !(var3 < 0.3125)) {
                    return py.f(var1 * 32.0);
                }

                return py.c(var1 * 32.0);
            case c:
                if (var3 > 0.0) {
                    return py.c(var1 * 32.0);
                }

                return py.f(var1 * 32.0);
            case d:
                if (var3 < 0.0 ? !(var3 < -0.1875) : !(var3 < 0.1875)) {
                    return py.c(var1 * 32.0);
                }

                return py.f(var1 * 32.0);
            case e:
                if (var3 < 0.0 ? !(var3 < -0.1875) : !(var3 < 0.1875)) {
                    return py.f(var1 * 32.0);
                }

                return py.c(var1 * 32.0);
            case f:
            default:
                return var3 > 0.0 ? py.f(var1 * 32.0) : py.c(var1 * 32.0);
        }
    }
}

