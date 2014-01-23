import java.util.Comparator;

class afp implements Comparator {
    afp(afo var1) {
        this.a = var1;
    }

    public int a(afq var1, afq var2) {
        if (var1 instanceof afs && var2 instanceof afr) {
            return 1;
        } else if (var2 instanceof afs && var1 instanceof afr) {
            return -1;
        } else if (var2.a() < var1.a()) {
            return -1;
        } else {
            return var2.a() > var1.a() ? 1 : 0;
        }
    }
}

