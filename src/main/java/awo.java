import java.util.concurrent.Callable;

class awo implements Callable {
    awo(awl var1) {
        this.a = var1;
    }

    public String a() {
        return this.a.getClass().getCanonicalName();
    }
}

