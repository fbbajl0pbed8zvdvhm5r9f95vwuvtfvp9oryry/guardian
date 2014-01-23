import java.util.concurrent.Callable;

class rv implements Callable {
    rv(ru var1) {
        this.a = var1;
    }

    public String a() {
        return sc.b(this.a) + " (" + this.a.getClass().getCanonicalName() + ")";
    }
}

