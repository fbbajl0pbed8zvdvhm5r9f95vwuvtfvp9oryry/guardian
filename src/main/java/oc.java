import java.util.concurrent.Callable;

class oc implements Callable {
    oc(oa var1, gf var2) {
        this.b = var1;
        this.a = var2;
    }

    public String a() {
        return this.a.getClass().getCanonicalName();
    }
}

